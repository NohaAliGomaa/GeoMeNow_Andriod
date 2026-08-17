package com.noha.geoar.core.render

import android.opengl.GLES20
import android.opengl.Matrix
import com.google.ar.core.Pose
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

internal class SimpleCubeRenderer {
    private val vertices: FloatBuffer = floatBufferOf(VERTICES)
    private val indices: ShortBuffer = shortBufferOf(INDICES)
    private var program = 0
    private var positionAttribute = 0
    private var matrixUniform = 0
    private var colorUniform = 0

    fun createOnGlThread() {
        program = GlUtils.createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        positionAttribute = GLES20.glGetAttribLocation(program, "a_Position")
        matrixUniform = GLES20.glGetUniformLocation(program, "u_MvpMatrix")
        colorUniform = GLES20.glGetUniformLocation(program, "u_Color")
    }

    fun draw(
        anchorPose: Pose,
        cameraView: FloatArray,
        cameraProjection: FloatArray,
        scaleMeters: Float
    ) {
        val model = FloatArray(16)
        val viewModel = FloatArray(16)
        val mvp = FloatArray(16)
        anchorPose.toMatrix(model, 0)
        Matrix.scaleM(model, 0, scaleMeters, scaleMeters, scaleMeters)
        Matrix.multiplyMM(viewModel, 0, cameraView, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, cameraProjection, 0, viewModel, 0)

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(matrixUniform, 1, false, mvp, 0)
        GLES20.glUniform4f(colorUniform, 0.55f, 0.25f, 1.0f, 1.0f)
        vertices.position(0)
        GLES20.glVertexAttribPointer(
            positionAttribute,
            3,
            GLES20.GL_FLOAT,
            false,
            0,
            vertices
        )
        GLES20.glEnableVertexAttribArray(positionAttribute)
        indices.position(0)
        GLES20.glDrawElements(
            GLES20.GL_TRIANGLES,
            INDICES.size,
            GLES20.GL_UNSIGNED_SHORT,
            indices
        )
        GLES20.glDisableVertexAttribArray(positionAttribute)
    }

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
        val VERTICES = floatArrayOf(
            -0.5f, 0f, -0.5f,
            0.5f, 0f, -0.5f,
            0.5f, 1f, -0.5f,
            -0.5f, 1f, -0.5f,
            -0.5f, 0f, 0.5f,
            0.5f, 0f, 0.5f,
            0.5f, 1f, 0.5f,
            -0.5f, 1f, 0.5f
        )
        val INDICES = shortArrayOf(
            0, 1, 2, 0, 2, 3,
            1, 5, 6, 1, 6, 2,
            5, 4, 7, 5, 7, 6,
            4, 0, 3, 4, 3, 7,
            3, 2, 6, 3, 6, 7,
            4, 5, 1, 4, 1, 0
        )
        const val VERTEX_SHADER = """
            uniform mat4 u_MvpMatrix;
            attribute vec4 a_Position;
            void main() {
                gl_Position = u_MvpMatrix * a_Position;
            }
        """
        const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 u_Color;
            void main() {
                gl_FragColor = u_Color;
            }
        """
    }
}
