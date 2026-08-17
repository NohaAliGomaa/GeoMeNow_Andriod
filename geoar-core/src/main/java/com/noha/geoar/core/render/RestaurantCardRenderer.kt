package com.noha.geoar.core.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.net.Uri
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import android.util.Log
import com.google.ar.core.Pose
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.navigation.NavigationCardData
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.hypot

/**
 * Renders a camera-facing restaurant card at a geospatial anchor.
 * Card layout mirrors the map marker: image, name, rating, distance.
 *
 * Uses a Y-up cylindrical/spherical billboard so the front always faces the
 * user, with smoothed rotation and per-card texture reuse.
 */
internal class RestaurantCardRenderer(
    private val context: Context
) {
    private val vertices: FloatBuffer = floatBufferOf(VERTICES)
    private val uvs: FloatBuffer = floatBufferOf(UVS)
    private val indices: ShortBuffer = shortBufferOf(INDICES)
    private var program = 0
    private var positionAttribute = 0
    private var uvAttribute = 0
    private var matrixUniform = 0
    private var textureUniform = 0
    private var alphaUniform = 0
    private var fallbackTextureId = 0

    /** Successful decode cache only — failures are not cached so retries can succeed. */
    private val imageCache = mutableMapOf<String, Bitmap>()
    private val textureIds = ConcurrentHashMap<String, Int>()
    private val textureKeys = ConcurrentHashMap<String, String>()
    /** Smoothed cylindrical yaw (degrees) per card — Y-axis billboard only. */
    private val smoothedYawDegrees = ConcurrentHashMap<String, Double>()

    fun createOnGlThread() {
        program = GlUtils.createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        positionAttribute = GLES20.glGetAttribLocation(program, "a_Position")
        uvAttribute = GLES20.glGetAttribLocation(program, "a_UV")
        matrixUniform = GLES20.glGetUniformLocation(program, "u_MvpMatrix")
        textureUniform = GLES20.glGetUniformLocation(program, "u_Texture")
        alphaUniform = GLES20.glGetUniformLocation(program, "u_Alpha")
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        fallbackTextureId = textures[0]
    }

    /**
     * Draws one card. [alpha] in 0…1 for fade. [scaleMultiplier] for appear scale.
     * Distance text updates only when [distanceBucket] changes (avoids per-meter rebuilds).
     */
    fun draw(
        cardId: String,
        cardData: NavigationCardData,
        distanceBucket: Int,
        anchorPose: Pose,
        cameraPose: Pose,
        cameraView: FloatArray,
        cameraProjection: FloatArray,
        widthMeters: Float = 1.2f,
        heightMeters: Float = 0.9f,
        alpha: Float = 1f,
        scaleMultiplier: Float = 1f,
        billboardSmoothing: Float = 0.18f
    ) {
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        if (clampedAlpha <= 0.01f) return

        val textureId = ensureCardTexture(cardId, cardData, distanceBucket)
        val scale = scaleMultiplier.coerceIn(0.5f, 1.25f)
        val w = widthMeters * scale
        val h = heightMeters * scale
        if (!w.isFinite() || !h.isFinite() || w <= 0f || h <= 0f) return

        val model = FloatArray(16)
        if (!buildBillboardModel(
                model = model,
                cardId = cardId,
                anchorPose = anchorPose,
                cameraPose = cameraPose,
                smoothing = billboardSmoothing
            )
        ) {
            return
        }
        Matrix.scaleM(model, 0, w, h, 1f)

        val viewModel = FloatArray(16)
        val mvp = FloatArray(16)
        Matrix.multiplyMM(viewModel, 0, cameraView, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, cameraProjection, 0, viewModel, 0)

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        // Reduce z-fighting against ground / overlapping cards.
        GLES20.glEnable(GLES20.GL_POLYGON_OFFSET_FILL)
        GLES20.glPolygonOffset(-1.2f, -1.2f)
        // Soft fades should not write opaque depth.
        GLES20.glDepthMask(clampedAlpha >= 0.95f)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(matrixUniform, 1, false, mvp, 0)
        GLES20.glUniform1f(alphaUniform, clampedAlpha)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(textureUniform, 0)

        vertices.position(0)
        GLES20.glVertexAttribPointer(positionAttribute, 3, GLES20.GL_FLOAT, false, 0, vertices)
        GLES20.glEnableVertexAttribArray(positionAttribute)
        uvs.position(0)
        GLES20.glVertexAttribPointer(uvAttribute, 2, GLES20.GL_FLOAT, false, 0, uvs)
        GLES20.glEnableVertexAttribArray(uvAttribute)
        indices.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, INDICES.size, GLES20.GL_UNSIGNED_SHORT, indices)
        GLES20.glDisableVertexAttribArray(positionAttribute)
        GLES20.glDisableVertexAttribArray(uvAttribute)

        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    fun forgetCard(cardId: String) {
        smoothedYawDegrees.remove(cardId)
        textureKeys.remove(cardId)
        textureIds.remove(cardId)?.let { id ->
            if (id != 0 && id != fallbackTextureId) {
                GLES20.glDeleteTextures(1, intArrayOf(id), 0)
            }
        }
    }

    fun projectCenterToScreen(
        anchorPose: Pose,
        cameraView: FloatArray,
        cameraProjection: FloatArray,
        viewportWidth: Int,
        viewportHeight: Int
    ): Pair<Float, Float>? {
        val view = FloatArray(4)
        val clip = FloatArray(4)
        Matrix.multiplyMV(
            view, 0, cameraView, 0,
            floatArrayOf(anchorPose.tx(), anchorPose.ty(), anchorPose.tz(), 1f), 0
        )
        Matrix.multiplyMV(clip, 0, cameraProjection, 0, view, 0)
        if (clip[3] == 0f) return null
        val ndcX = clip[0] / clip[3]
        val ndcY = clip[1] / clip[3]
        val ndcZ = clip[2] / clip[3]
        if (ndcZ < -1f || ndcZ > 1f) return null
        val sx = (ndcX + 1f) * 0.5f * viewportWidth
        val sy = (1f - ndcY) * 0.5f * viewportHeight
        return sx to sy
    }

    /**
     * True cylindrical Y-up billboard (Live View style):
     * - Front always faces the camera on the horizontal plane
     * - Never pitch or roll (text stays upright)
     * - Yaw is angle-slerped with a deadzone so standing still never shimmers
     * - Large turns use faster blend; tiny noise is ignored
     */
    private fun buildBillboardModel(
        model: FloatArray,
        cardId: String,
        anchorPose: Pose,
        cameraPose: Pose,
        smoothing: Float
    ): Boolean {
        val ax = anchorPose.tx()
        val ay = anchorPose.ty()
        val az = anchorPose.tz()
        val cx = cameraPose.tx()
        val cz = cameraPose.tz()
        if (!AngleMath.isValidPosition(ax, ay, az) ||
            !cx.isFinite() || !cz.isFinite()
        ) {
            return false
        }

        // Horizontal-only look vector — ignore camera pitch (prevents tipped / edge-on cards).
        val dx = cx - ax
        val dz = cz - az
        val horiz = hypot(dx.toDouble(), dz.toDouble())
        if (horiz < 1e-4 || !horiz.isFinite()) {
            // Degenerate (camera almost over the card): keep last yaw if we have one.
            val fallbackYaw = smoothedYawDegrees[cardId] ?: return false
            return writeBillboardMatrix(model, ax, ay, az, fallbackYaw)
        }

        val targetYaw = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble()))
        val previousYaw = smoothedYawDegrees[cardId]
        val yaw = if (previousYaw == null) {
            targetYaw
        } else {
            val delta = AngleMath.shortestDeltaDegrees(previousYaw, targetYaw)
            val absDelta = kotlin.math.abs(delta)
            when {
                // Ignore micro heading noise while the user is standing still.
                absDelta < BILLBOARD_DEADZONE_DEGREES -> previousYaw
                else -> {
                    // Adaptive blend: snappier for large turns, gentle for small ones.
                    val base = smoothing.coerceIn(0.06f, 0.28f).toDouble()
                    val factor = when {
                        absDelta > 45.0 -> (base * 2.4).coerceAtMost(0.55)
                        absDelta > 15.0 -> (base * 1.6).coerceAtMost(0.40)
                        else -> base
                    }
                    previousYaw + delta * factor
                }
            }
        }
        smoothedYawDegrees[cardId] = yaw
        return writeBillboardMatrix(model, ax, ay, az, yaw)
    }

    /**
     * Builds a rotation with world-up locked and local +Z facing [yawDegrees]
     * (direction toward the camera on the XZ plane).
     */
    private fun writeBillboardMatrix(
        model: FloatArray,
        ax: Float,
        ay: Float,
        az: Float,
        yawDegrees: Double
    ): Boolean {
        val yawRad = Math.toRadians(yawDegrees)
        // forward (toward camera) on XZ from atan2(dx, dz)
        val fx = kotlin.math.sin(yawRad).toFloat()
        val fz = kotlin.math.cos(yawRad).toFloat()
        // right = worldUp × forward
        var rx = fz
        var rz = -fx
        val rLen = hypot(rx.toDouble(), rz.toDouble()).toFloat()
        if (rLen < 1e-4f) return false
        rx /= rLen
        rz /= rLen

        Matrix.setIdentityM(model, 0)
        // Column 0 = right, column 1 = up, column 2 = forward (local +Z = front face)
        model[0] = rx
        model[1] = 0f
        model[2] = rz
        model[4] = 0f
        model[5] = 1f
        model[6] = 0f
        model[8] = fx
        model[9] = 0f
        model[10] = fz
        model[12] = ax
        model[13] = ay
        model[14] = az
        return true
    }

    private fun ensureCardTexture(
        cardId: String,
        data: NavigationCardData,
        distanceBucket: Int
    ): Int {
        val key = textureIdentity(data, distanceBucket)
        val existingKey = textureKeys[cardId]
        val existingId = textureIds[cardId]
        if (existingKey == key && existingId != null && existingId != 0) {
            return existingId
        }

        val bitmap = renderCardBitmap(data, distanceBucket)
        val texId = existingId?.takeIf { it != 0 } ?: run {
            val ids = IntArray(1)
            GLES20.glGenTextures(1, ids, 0)
            ids[0]
        }
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        bitmap.recycle()

        textureIds[cardId] = texId
        textureKeys[cardId] = key
        return texId
    }

    private fun textureIdentity(data: NavigationCardData, distanceBucket: Int): String =
        "${data.id}|${data.title}|${data.rating}|${data.imageUrl}|${data.imageResId}|$distanceBucket"

    private fun renderCardBitmap(data: NavigationCardData, distanceBucket: Int): Bitmap {
        val width = 512
        val height = 420
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val imageHeight = 200
        val image = resolveRestaurantImage(data)
        if (image != null) {
            val dest = Rect(0, 0, width, imageHeight)
            canvas.drawBitmap(image, null, dest, null)
        } else {
            // Clean house-icon header — never leave a blank/white image region.
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B2230")
            }
            canvas.drawRect(0f, 0f, width.toFloat(), imageHeight.toFloat(), headerPaint)
            val cx = width / 2f
            val cy = imageHeight / 2f
            val housePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#008CA0")
                style = Paint.Style.FILL
            }
            val roof = android.graphics.Path().apply {
                moveTo(cx, cy - 56f)
                lineTo(cx + 56f, cy - 2f)
                lineTo(cx - 56f, cy - 2f)
                close()
            }
            canvas.drawPath(roof, housePaint)
            canvas.drawRect(cx - 36f, cy - 4f, cx + 36f, cy + 48f, housePaint)
            val door = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2230") }
            canvas.drawRect(cx - 10f, cy + 12f, cx + 10f, cy + 48f, door)
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#008CA0")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val distancePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 28f
        }

        val title = if (data.title.length > 24) data.title.take(21) + "…" else data.title
        val textTop = imageHeight.toFloat()
        canvas.drawText(title, 24f, textTop + 44f, titlePaint)

        val description = data.description.takeIf { it.isNotBlank() }
        if (description != null) {
            val desc = if (description.length > 34) description.take(31) + "…" else description
            canvas.drawText(desc, 24f, textTop + 88f, metaPaint)
        } else {
            canvas.drawText("Property", 24f, textTop + 88f, metaPaint)
        }

        val distanceMeters = data.distanceMeters
            ?: (distanceBucket * DISTANCE_BUCKET_METERS).toDouble()
        val label = if (distanceMeters >= 1000) {
            String.format("%.1f km", distanceMeters / 1000.0)
        } else {
            "${distanceMeters.toInt().coerceAtLeast(0)} m"
        }
        canvas.drawText(label, 24f, textTop + 132f, distancePaint)

        return bitmap
    }

    private fun resolveRestaurantImage(data: NavigationCardData): Bitmap? {
        // Prefer bundled drawable first — mock CDN URLs often fail and left blank cards.
        val resId = data.imageResId
        if (resId != null && resId != 0) {
            val fromRes = runCatching {
                BitmapFactory.decodeResource(context.resources, resId)
            }.onFailure {
                Log.e(TAG, "Failed to decode imageResId=$resId", it)
            }.getOrNull()
            if (fromRes != null) return fromRes
        }

        val primary = data.imageUrl?.takeIf { it.isNotBlank() }
        if (primary != null) {
            val loaded = loadImage(primary)
            if (loaded != null) return loaded
            Log.w(TAG, "Failed to load imageUrl=$primary for card id=${data.id}")
        }
        return null
    }

    private fun loadImage(imageUrl: String): Bitmap? {
        imageCache[imageUrl]?.let { return it }

        val bitmap = runCatching { decodeImageSource(imageUrl) }
            .onFailure { Log.e(TAG, "decodeImageSource failed for $imageUrl", it) }
            .getOrNull()

        if (bitmap != null) {
            imageCache[imageUrl] = bitmap
        }
        return bitmap
    }

    private fun decodeImageSource(imageUrl: String): Bitmap? {
        if (imageUrl.startsWith("/")) {
            val file = File(imageUrl)
            if (!file.exists()) return null
            return BitmapFactory.decodeFile(file.absolutePath)
        }

        if (imageUrl.startsWith("android.resource://")) {
            val id = imageUrl.substringAfterLast('/').toIntOrNull() ?: return null
            return BitmapFactory.decodeResource(context.resources, id)
        }

        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            val connection = URL(imageUrl).openConnection() as HttpURLConnection
            connection.connectTimeout = 3000
            connection.readTimeout = 3000
            return connection.inputStream.use { BitmapFactory.decodeStream(it) }
        }

        val uri = Uri.parse(imageUrl)
        when (uri.scheme) {
            "content" -> {
                return context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
            }
            "file" -> {
                val path = uri.path ?: return null
                val file = File(path)
                if (!file.exists()) return null
                return BitmapFactory.decodeFile(file.absolutePath)
            }
            else -> {
                val file = File(imageUrl)
                if (file.exists()) return BitmapFactory.decodeFile(file.absolutePath)
                return null
            }
        }
    }

    fun release() {
        textureIds.values.forEach { id ->
            if (id != 0) GLES20.glDeleteTextures(1, intArrayOf(id), 0)
        }
        textureIds.clear()
        textureKeys.clear()
        smoothedYawDegrees.clear()
        if (fallbackTextureId != 0) {
            GLES20.glDeleteTextures(1, intArrayOf(fallbackTextureId), 0)
            fallbackTextureId = 0
        }
        imageCache.values.forEach { it.recycle() }
        imageCache.clear()
    }

    private fun floatBufferOf(values: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(values.size * Float.SIZE_BYTES)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(values); position(0) }

    private fun shortBufferOf(values: ShortArray): ShortBuffer =
        ByteBuffer.allocateDirect(values.size * Short.SIZE_BYTES)
            .order(ByteOrder.nativeOrder()).asShortBuffer()
            .apply { put(values); position(0) }

    companion object {
        const val DISTANCE_BUCKET_METERS = 5
        private const val TAG = "RestaurantCardRenderer"
        /** Ignore sub-degree pose noise so cards don't shimmer while standing still. */
        private const val BILLBOARD_DEADZONE_DEGREES = 4.0

        fun distanceBucket(meters: Double): Int =
            (meters.coerceAtLeast(0.0) / DISTANCE_BUCKET_METERS).toInt()

        private val VERTICES = floatArrayOf(
            -0.5f, -0.5f, 0f, 0.5f, -0.5f, 0f,
            0.5f, 0.5f, 0f, -0.5f, 0.5f, 0f
        )
        private val UVS = floatArrayOf(0f, 1f, 1f, 1f, 1f, 0f, 0f, 0f)
        private val INDICES = shortArrayOf(0, 1, 2, 0, 2, 3)
        private const val VERTEX_SHADER = """
            uniform mat4 u_MvpMatrix;
            attribute vec4 a_Position;
            attribute vec2 a_UV;
            varying vec2 v_UV;
            void main() {
                gl_Position = u_MvpMatrix * a_Position;
                v_UV = a_UV;
            }
        """
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D u_Texture;
            uniform float u_Alpha;
            varying vec2 v_UV;
            void main() {
                vec4 color = texture2D(u_Texture, v_UV);
                gl_FragColor = vec4(color.rgb, color.a * u_Alpha);
            }
        """
    }
}
