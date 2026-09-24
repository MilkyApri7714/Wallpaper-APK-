package com.example.chibiwallpaper.render

import android.opengl.GLES20
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.min

/**
 * Scene thử nghiệm cho GIAI ĐOẠN 2: một tam giác màu xoay đều ở giữa màn hình.
 * Chạm vào màn hình -> tam giác trượt mượt tới điểm chạm (xác nhận GL thread nhận được touch).
 *
 * Nếu thấy tam giác xoay = EGL context + shader + render loop đều đang chạy đúng.
 * Sang Giai đoạn 3, scene này được thay bằng scene vẽ model Cubism.
 */
class DemoTriangleScene : GLScene {

    private companion object {
        const val TAG = "ChibiGL"
        const val FLOATS_PER_VERTEX = 5 // x, y, r, g, b
        const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4

        // Tam giác đều bán kính 1 (đơn vị tương đối), mỗi đỉnh một màu.
        val VERTICES = floatArrayOf(
            0.000f, 1.0f, 1.0f, 0.35f, 0.45f,
            -0.866f, -0.5f, 0.35f, 1.0f, 0.55f,
            0.866f, -0.5f, 0.40f, 0.55f, 1.0f
        )

        const val VERTEX_SHADER = """
            attribute vec2 aPos;
            attribute vec3 aColor;
            uniform float uAngle;
            uniform vec2 uScale;
            uniform vec2 uOffset;
            varying vec3 vColor;
            void main() {
                float c = cos(uAngle);
                float s = sin(uAngle);
                vec2 p = vec2(aPos.x * c - aPos.y * s, aPos.x * s + aPos.y * c);
                gl_Position = vec4(p * uScale + uOffset, 0.0, 1.0);
                vColor = aColor;
            }
        """

        const val FRAGMENT_SHADER = """
            precision mediump float;
            varying vec3 vColor;
            void main() {
                gl_FragColor = vec4(vColor, 1.0);
            }
        """
    }

    private val vertexBuffer: FloatBuffer =
        ByteBuffer.allocateDirect(VERTICES.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(VERTICES)
                position(0)
            }

    // Handle GL (chỉ hợp lệ trong vòng đời một context)
    private var program = 0
    private var aPos = -1
    private var aColor = -1
    private var uAngle = -1
    private var uScale = -1
    private var uOffset = -1

    private var width = 1
    private var height = 1
    private var angle = 0f
    private var offsetX = 0f // NDC
    private var offsetY = 0f
    private var targetX = 0f
    private var targetY = 0f

    override fun onContextCreated() {
        program = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        if (program == 0) return
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aColor = GLES20.glGetAttribLocation(program, "aColor")
        uAngle = GLES20.glGetUniformLocation(program, "uAngle")
        uScale = GLES20.glGetUniformLocation(program, "uScale")
        uOffset = GLES20.glGetUniformLocation(program, "uOffset")
        Log.d(TAG, "DemoTriangleScene: shader OK")
    }

    override fun onSurfaceChanged(width: Int, height: Int) {
        this.width = width
        this.height = height
    }

    override fun onDrawFrame(deltaSeconds: Float) {
        if (program == 0) return

        angle += deltaSeconds * 1.5f
        val follow = min(1f, deltaSeconds * 8f)
        offsetX += (targetX - offsetX) * follow
        offsetY += (targetY - offsetY) * follow

        // Bán kính tam giác = 12% cạnh ngắn của màn hình, đổi sang NDC theo từng trục để không bị méo.
        val radiusPx = 0.12f * min(width, height)
        val scaleX = 2f * radiusPx / width
        val scaleY = 2f * radiusPx / height

        GLES20.glUseProgram(program)
        GLES20.glUniform1f(uAngle, angle)
        GLES20.glUniform2f(uScale, scaleX, scaleY)
        GLES20.glUniform2f(uOffset, offsetX, offsetY)

        vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, vertexBuffer)
        GLES20.glEnableVertexAttribArray(aPos)
        vertexBuffer.position(2)
        GLES20.glVertexAttribPointer(aColor, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, vertexBuffer)
        GLES20.glEnableVertexAttribArray(aColor)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3)

        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aColor)
    }

    override fun onTouch(x: Float, y: Float) {
        // Pixel (gốc trên-trái) -> NDC (gốc giữa, trục Y hướng lên)
        targetX = x / width * 2f - 1f
        targetY = 1f - y / height * 2f
    }

    override fun onContextDestroyed() {
        // Tài nguyên GL tự giải phóng cùng context; chỉ bỏ handle.
        program = 0
        aPos = -1
        aColor = -1
        uAngle = -1
        uScale = -1
        uOffset = -1
    }

    // ---- Helper shader ----

    private fun buildProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        if (vs == 0 || fs == 0) return 0

        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)

        val status = IntArray(1)
        GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Link program lỗi: ${GLES20.glGetProgramInfoLog(prog)}")
            GLES20.glDeleteProgram(prog)
            return 0
        }
        // Shader đã gắn vào program, có thể xoá object shader.
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return prog
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source.trimIndent())
        GLES20.glCompileShader(shader)

        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Compile shader lỗi: ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }
}
