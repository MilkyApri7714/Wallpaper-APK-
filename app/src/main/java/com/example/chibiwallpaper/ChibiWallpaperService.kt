package com.example.chibiwallpaper

import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.chibiwallpaper.render.DemoTriangleScene
import com.example.chibiwallpaper.render.GLRenderer

/**
 * GIAI ĐOẠN 2 — Engine không còn vẽ bằng Canvas nữa.
 *
 * Engine chỉ làm nhiệm vụ "cầu nối vòng đời": chuyển các callback của WallpaperService
 * sang GLRenderer (chạy trên GL thread riêng). Mọi logic vẽ nằm trong GLScene.
 *
 * Lưu ý: một Surface chỉ có thể có MỘT producer. Vì đã dùng EGL để vẽ lên surface,
 * TUYỆT ĐỐI không gọi holder.lockCanvas() nữa (sẽ lỗi / trả về null).
 *
 * Giai đoạn 3 sẽ thay DemoTriangleScene bằng scene vẽ model Cubism (Slime/Chibi/Full).
 */
class ChibiWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = ChibiEngine()

    inner class ChibiEngine : Engine() {

        private val renderer = GLRenderer(scene = DemoTriangleScene(), targetFps = 30)

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            log("onCreate")
            setTouchEventsEnabled(true)
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            log("onSurfaceCreated")
            renderer.surfaceCreated(holder.surface)
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            log("onSurfaceChanged: ${width}x${height}")
            renderer.surfaceChanged(width, height)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            log("onVisibilityChanged: $visible")
            renderer.setVisible(visible)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            log("onSurfaceDestroyed")
            // Blocking: EGLSurface phải được huỷ xong trước khi Android thu hồi Surface.
            renderer.surfaceDestroyed()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            log("onDestroy")
            renderer.release()
            super.onDestroy()
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            if (event.action == MotionEvent.ACTION_DOWN) {
                renderer.onTouch(event.x, event.y)
            }
        }

        private fun log(msg: String) {
            android.util.Log.d("ChibiWallpaper", msg)
        }
    }
}
