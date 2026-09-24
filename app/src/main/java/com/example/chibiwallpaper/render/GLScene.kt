package com.example.chibiwallpaper.render

/**
 * Một "cảnh" được GLRenderer vẽ. TẤT CẢ hàm dưới đây đều được gọi trên GL thread
 * (thread "ChibiGL"), nên có thể gọi GLES20.* thoải mái bên trong.
 *
 * Giai đoạn 2: DemoTriangleScene implement interface này để kiểm tra pipeline.
 * Giai đoạn 3: một scene thật sẽ giữ 3 CubismModelWrapper (Slime/Chibi/Full)
 * và chọn model để vẽ theo state machine.
 */
interface GLScene {

    /** EGL context vừa được tạo mới (lần đầu, hoặc sau khi mất context). Tạo shader/texture/model ở đây. */
    fun onContextCreated()

    /** Kích thước surface thay đổi (kể cả lần đầu). GLRenderer đã glViewport(0, 0, width, height). */
    fun onSurfaceChanged(width: Int, height: Int)

    /** Vẽ một frame. GLRenderer đã glClear trước khi gọi. [deltaSeconds] đã bị chặn tối đa 0.1s. */
    fun onDrawFrame(deltaSeconds: Float)

    /** Chạm xuống màn hình, toạ độ pixel (gốc trên-trái). */
    fun onTouch(x: Float, y: Float)

    /**
     * Context sắp bị huỷ (hoặc đã mất). Khi context bị huỷ, mọi tài nguyên GL (program, texture, buffer...)
     * tự được giải phóng — scene chỉ cần bỏ các handle đang giữ, KHÔNG cần gọi glDelete*.
     */
    fun onContextDestroyed()
}
