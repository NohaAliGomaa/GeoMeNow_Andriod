package com.noha.geoar.core.render

import android.opengl.GLES20
import android.opengl.Matrix
import android.util.Log
import com.google.ar.core.Pose
import com.noha.geoar.core.model.AngleMath
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.max
import kotlin.math.sin

/**
 * Navigation marker used by both GeoLearning and GeoMeNow.
 *
 * The navigation cue is intentionally rendered as a camera-facing billboard in
 * camera space.  This avoids the classic AR failure where a flat arrow is laid
 * on a world plane and becomes a thin cyan line when the phone looks at it from
 * the side.  The silhouette is a clean, wide Live-View-style arrow with a short
 * shaft, broad shoulders and a clear triangular tip.
 */
internal class NavigationArrowRenderer {
    private lateinit var arrowMesh: Mesh
    private lateinit var outlineMesh: Mesh
    private lateinit var glowMesh: Mesh

    var backgroundCenterNdcX: Float = 0f
    var backgroundCenterNdcY: Float = 0f

    private var litProgram = 0
    private var unlitProgram = 0

    private var litPosition = 0
    private var litNormal = 0
    private var litMvp = 0
    private var litModel = 0
    private var litColor = 0
    private var litEmissive = 0
    private var litLightDir = 0

    private var unlitPosition = 0
    private var unlitMvp = 0
    private var unlitColor = 0

    private var animationPhase = 0f

    fun createOnGlThread() {
        arrowMesh = buildArrowMesh()
        outlineMesh = buildArrowMesh(inflate = 1.055f)
        glowMesh = buildArrowMesh(inflate = 1.13f)

        litProgram = GlUtils.createProgram(LIT_VERTEX, LIT_FRAGMENT)
        litPosition = GLES20.glGetAttribLocation(litProgram, "a_Position")
        litNormal = GLES20.glGetAttribLocation(litProgram, "a_Normal")
        litMvp = GLES20.glGetUniformLocation(litProgram, "u_MvpMatrix")
        litModel = GLES20.glGetUniformLocation(litProgram, "u_ModelMatrix")
        litColor = GLES20.glGetUniformLocation(litProgram, "u_Color")
        litEmissive = GLES20.glGetUniformLocation(litProgram, "u_Emissive")
        litLightDir = GLES20.glGetUniformLocation(litProgram, "u_LightDir")

        unlitProgram = GlUtils.createProgram(UNLIT_VERTEX, UNLIT_FRAGMENT)
        unlitPosition = GLES20.glGetAttribLocation(unlitProgram, "a_Position")
        unlitMvp = GLES20.glGetUniformLocation(unlitProgram, "u_MvpMatrix")
        unlitColor = GLES20.glGetUniformLocation(unlitProgram, "u_Color")
    }

    /**
     * Kept for the existing geo-anchored API.  World-space cards may still use
     * this renderer, but the navigation controller currently prefers the
     * camera-space marker so the cue cannot disappear outside the camera FOV.
     */
    fun drawWorldSpace(
        arrowPose: Pose,
        cameraView: FloatArray,
        cameraProjection: FloatArray,
        headingDegrees: Double,
        distanceRemainingMeters: Double = 50.0,
        baseScaleMeters: Float = 1.35f
    ) {
        val tx = arrowPose.tx()
        val ty = arrowPose.ty()
        val tz = arrowPose.tz()
        if (!AngleMath.isValidPosition(tx, ty, tz)) {
            Log.e(TAG, "Arrow SKIP — non-finite pose [$tx, $ty, $tz]")
            return
        }
        val safeHeading = AngleMath.sanitizeDegrees(headingDegrees, fallback = 0.0)
        val animation = nextAnimationFrame()
        val local = FloatArray(16)
        Matrix.setIdentityM(local, 0)
        Matrix.rotateM(local, 0, -safeHeading.toFloat(), 0f, 1f, 0f)
        Matrix.translateM(local, 0, 0f, animation.floatY, -animation.glide)
        Matrix.scaleM(local, 0, baseScaleMeters, baseScaleMeters, baseScaleMeters)

        val anchor = FloatArray(16)
        arrowPose.toMatrix(anchor, 0)
        val world = FloatArray(16)
        Matrix.multiplyMM(world, 0, anchor, 0, local, 0)
        val viewModel = FloatArray(16)
        val mvp = FloatArray(16)
        Matrix.multiplyMM(viewModel, 0, cameraView, 0, world, 0)
        Matrix.multiplyMM(mvp, 0, cameraProjection, 0, viewModel, 0)

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        drawGlow(mvp, animation.pulse)
        drawOutline(mvp, world)
        drawSolidArrow(mvp, world, animation.pulse)
    }

    /**
     * Draw a stable camera-facing navigation arrow.
     *
     * Positive relative bearing means the destination is to the right, so the
     * arrow rotates clockwise on screen.  No X/Y tilt and no roll are applied:
     * the silhouette therefore remains a proper arrow from every phone angle.
     */
    fun drawCameraSpace(
        cameraProjection: FloatArray,
        relativeBearingDegrees: Double,
        distanceRemainingMeters: Double = 50.0,
        baseScaleMeters: Float = 1.15f,
        ndcCenterX: Double = 0.0,
        ndcCenterY: Double = 0.0
    ) {
        val animation = nextAnimationFrame()
        val distanceScale = distanceScaleFactor(distanceRemainingMeters)
        val scale = (baseScaleMeters * distanceScale * animation.pulse).coerceIn(0.95f, 1.55f)
        // Keep a signed relative bearing (−180…180]. sanitizeDegrees maps negatives
        // into [0,360) which made left turns draw hard-right while HUD said "Go Straight".
        val bearing = AngleMath.shortestDeltaDegrees(0.0, relativeBearingDegrees)
            .toFloat()
            .coerceIn(-135f, 135f)

        val centerX = if (ndcCenterX != 0.0 || ndcCenterY != 0.0) {
            ndcCenterX.toFloat()
        } else {
            backgroundCenterNdcX
        }
        val centerY = if (ndcCenterX != 0.0 || ndcCenterY != 0.0) {
            ndcCenterY.toFloat()
        } else {
            backgroundCenterNdcY
        }

        // The marker lives on a fixed camera ray.  Its visual size is controlled
        // by scale, not by the route distance, so it never becomes a long streak.
        var tx = 0f
        var ty = 0f
        var tz = -4.0f - animation.glide
        val invProj = FloatArray(16)
        if (Matrix.invertM(invProj, 0, cameraProjection, 0)) {
            val clip = floatArrayOf(centerX, centerY, -1f, 1f)
            val ray = FloatArray(4)
            Matrix.multiplyMV(ray, 0, invProj, 0, clip, 0)
            val w = if (ray[3].absoluteFiniteNonZero()) ray[3] else 1f
            val rx = ray[0] / w
            val ry = ray[1] / w
            val rz = ray[2] / w
            val depth = -4.0f
            val rayScale = if (rz.absoluteFiniteNonZero()) depth / rz else 1f
            tx = rx * rayScale
            ty = ry * rayScale + animation.floatY
            tz = rz * rayScale - animation.glide
        } else {
            ty = animation.floatY
        }

        val model = FloatArray(16)
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, tx, ty, tz)
        // +Y in the mesh is the arrow tip.  Positive bearing means turn right,
        // hence clockwise screen rotation is the negative Z rotation.
        Matrix.rotateM(model, 0, -bearing, 0f, 0f, 1f)
        Matrix.scaleM(model, 0, scale, scale, scale)

        val mvp = FloatArray(16)
        Matrix.multiplyMM(mvp, 0, cameraProjection, 0, model, 0)

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)

        drawGlow(mvp, animation.pulse)
        drawOutline(mvp, model)
        drawSolidArrow(mvp, model, animation.pulse)

        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private data class ArrowAnimationFrame(
        val floatY: Float,
        val pulse: Float,
        val glide: Float
    )

    private fun nextAnimationFrame(): ArrowAnimationFrame {
        animationPhase = (animationPhase + 0.035f) % (Math.PI.toFloat() * 2f)
        val wave = sin(animationPhase.toDouble()).toFloat()
        return ArrowAnimationFrame(
            floatY = wave * 0.025f,
            pulse = 1f + 0.018f * sin(animationPhase * 1.2f),
            glide = 0.045f + 0.015f * sin(animationPhase * 0.75f)
        )
    }

    private fun drawSolidArrow(mvp: FloatArray, model: FloatArray, pulse: Float) {
        GLES20.glUseProgram(litProgram)
        GLES20.glUniformMatrix4fv(litMvp, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(litModel, 1, false, model, 0)
        GLES20.glUniform3f(litLightDir, 0f, 0f, 1f)
        val emissive = 0.28f + 0.06f * ((pulse - 1f) / 0.018f).coerceIn(0f, 1f)
        GLES20.glUniform4f(litColor, 0.025f, 0.82f, 1.0f, 1.0f)
        GLES20.glUniform3f(litEmissive, 0.08f * emissive, 0.35f * emissive, 0.55f * emissive)
        drawLitMesh(arrowMesh)
    }

    private fun drawOutline(mvp: FloatArray, model: FloatArray) {
        GLES20.glUseProgram(unlitProgram)
        GLES20.glUniformMatrix4fv(unlitMvp, 1, false, mvp, 0)
        GLES20.glUniform4f(unlitColor, 0.55f, 0.96f, 1.0f, 0.92f)
        drawUnlitMesh(outlineMesh)
    }

    private fun drawGlow(mvp: FloatArray, pulse: Float) {
        GLES20.glUseProgram(unlitProgram)
        GLES20.glUniformMatrix4fv(unlitMvp, 1, false, mvp, 0)
        val alpha = 0.12f + 0.035f * ((pulse - 1f) / 0.018f).coerceIn(0f, 1f)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glUniform4f(unlitColor, 0.05f, 0.78f, 1.0f, alpha)
        drawUnlitMesh(glowMesh)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
    }

    private fun drawLitMesh(mesh: Mesh) {
        mesh.vertices.position(0)
        GLES20.glVertexAttribPointer(litPosition, 3, GLES20.GL_FLOAT, false, 24, mesh.vertices)
        GLES20.glEnableVertexAttribArray(litPosition)
        mesh.vertices.position(3)
        GLES20.glVertexAttribPointer(litNormal, 3, GLES20.GL_FLOAT, false, 24, mesh.vertices)
        GLES20.glEnableVertexAttribArray(litNormal)
        mesh.indices.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, GLES20.GL_UNSIGNED_SHORT, mesh.indices)
        GLES20.glDisableVertexAttribArray(litPosition)
        GLES20.glDisableVertexAttribArray(litNormal)
    }

    private fun drawUnlitMesh(mesh: Mesh) {
        mesh.vertices.position(0)
        GLES20.glVertexAttribPointer(unlitPosition, 3, GLES20.GL_FLOAT, false, 24, mesh.vertices)
        GLES20.glEnableVertexAttribArray(unlitPosition)
        mesh.indices.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, GLES20.GL_UNSIGNED_SHORT, mesh.indices)
        GLES20.glDisableVertexAttribArray(unlitPosition)
    }

    private fun distanceScaleFactor(distanceRemainingMeters: Double): Float {
        // Deliberately bounded. The HUD owns distance; the arrow owns direction.
        return 1.0f
    }

    private data class Mesh(
        val vertices: FloatBuffer,
        val indices: ShortBuffer,
        val indexCount: Int
    )

    /**
     * Camera-facing arrow silhouette.  Coordinates are X/Y in screen space and
     * Z=0 because the marker is placed in camera space at a fixed depth.
     *
     * Shape: short shaft + broad shoulders + pronounced triangular tip.  This is
     * intentionally close to the compact cyan marker used by GeoLearning.
     */
    private fun buildArrowMesh(inflate: Float = 1f): Mesh {
        val points = arrayOf(
            floatArrayOf(-0.24f, -0.62f), // shaft bottom-left
            floatArrayOf( 0.24f, -0.62f), // shaft bottom-right
            floatArrayOf( 0.24f, -0.05f), // neck right
            floatArrayOf( 0.76f, -0.05f), // shoulder right
            floatArrayOf( 0.00f,  0.92f), // clear arrow tip
            floatArrayOf(-0.76f, -0.05f), // shoulder left
            floatArrayOf(-0.24f, -0.05f)  // neck left
        )

        val positions = FloatArray(points.size * 6)
        for (i in points.indices) {
            val base = i * 6
            positions[base] = points[i][0] * inflate
            positions[base + 1] = points[i][1] * inflate
            positions[base + 2] = 0f
            positions[base + 3] = 0f
            positions[base + 4] = 0f
            positions[base + 5] = 1f
        }

        // Explicit triangulation. The arrow has an inset shaft, so a generic
        // triangle fan would cross the concave shoulder corners and produce
        // the kind of broken/needle-like geometry we are avoiding.
        val indices = shortArrayOf(
            0, 1, 2,
            0, 2, 6,
            6, 2, 3,
            6, 3, 4,
            6, 4, 5
        ).map { it.toShort() }.toShortArray()

        return Mesh(
            vertices = floatBufferOf(positions),
            indices = shortBufferOf(indices),
            indexCount = indices.size
        )
    }

    private fun Float.absoluteFiniteNonZero(): Boolean = isFinite() && this != 0f

    private fun floatBufferOf(values: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(values.size * Float.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(values); position(0) }

    private fun shortBufferOf(values: ShortArray): ShortBuffer =
        ByteBuffer.allocateDirect(values.size * Short.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply { put(values); position(0) }

    private companion object {
        const val TAG = "NavigationArrow"

        const val LIT_VERTEX = """
            uniform mat4 u_MvpMatrix;
            uniform mat4 u_ModelMatrix;
            attribute vec4 a_Position;
            attribute vec3 a_Normal;
            varying vec3 v_Normal;
            void main() {
                v_Normal = vec3(u_ModelMatrix * vec4(a_Normal, 0.0));
                gl_Position = u_MvpMatrix * a_Position;
            }
        """

        const val LIT_FRAGMENT = """
            precision mediump float;
            uniform vec4 u_Color;
            uniform vec3 u_Emissive;
            uniform vec3 u_LightDir;
            varying vec3 v_Normal;
            void main() {
                vec3 n = normalize(v_Normal);
                float ndl = max(dot(n, normalize(u_LightDir)), 0.0);
                vec3 lit = u_Color.rgb * (0.72 + 0.28 * ndl) + u_Emissive;
                gl_FragColor = vec4(lit, u_Color.a);
            }
        """

        const val UNLIT_VERTEX = """
            uniform mat4 u_MvpMatrix;
            attribute vec4 a_Position;
            void main() {
                gl_Position = u_MvpMatrix * a_Position;
            }
        """

        const val UNLIT_FRAGMENT = """
            precision mediump float;
            uniform vec4 u_Color;
            void main() {
                gl_FragColor = u_Color;
            }
        """
    }
}
