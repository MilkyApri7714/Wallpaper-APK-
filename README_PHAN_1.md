# Phần 1 — Nền tảng WallpaperService (tương ứng Giai đoạn 1 trong plan)

## Đã làm
- Project Android Studio tối thiểu (Kotlin, Gradle Kotlin DSL, minSdk 26).
- `AndroidManifest.xml` + `res/xml/wallpaper.xml` khai báo đúng chuẩn live wallpaper.
- `ChibiWallpaperService.kt`: `WallpaperService` + `Engine` vẽ nền màu + chữ bằng
  `Canvas` thường (chưa OpenGL — đó là Phần 2), có log vòng đời trong Logcat
  (tag `ChibiWallpaper`), và đã bật `setTouchEventsEnabled(true)` để test chạm sớm
  (hiện chỉ vẽ lại text vị trí chạm, logic double-tap thật sẽ vào Giai đoạn 4).

## Cách chạy thử
1. Mở thư mục `chibi_wallpaper/` bằng Android Studio (Open an existing project).
2. Đợi Gradle sync xong (cần mạng để tải Android Gradle Plugin + Kotlin plugin
   lần đầu).
3. Chạy `app` lên máy thật hoặc emulator (icon Run bình thường — app không có
   Activity nên chỉ cài APK, không tự mở gì cả, đó là bình thường).
4. Vào **Cài đặt > Hình nền (Wallpaper) > Hình nền động (Live Wallpapers)**,
   chọn **Chibi Wallpaper**, bấm **Đặt hình nền**.
5. Về Home screen: sẽ thấy nền tím than + dòng chữ "Chibi Wallpaper — Giai đoạn 1 OK".
   Chạm vào màn hình sẽ thấy dòng text tọa độ chạm cập nhật.
6. Mở Logcat, filter tag `ChibiWallpaper`, khóa/mở máy hoặc chuyển app để xem
   vòng đời `onVisibilityChanged` hoạt động đúng (không vẽ khi không hiển thị
   — quan trọng để tiết kiệm pin, sẽ càng quan trọng hơn khi có OpenGL render
   loop thật ở Phần 2).

## Việc CHƯA làm (cố tình để dành cho các phần sau)
- OpenGL/EGL context riêng, dùng chung cho cả 3 model → **Phần 2**
- Load Cubism SDK for Java + 3 model Slime/Chibi/Full → **Phần 2**
- State machine 6 trạng thái + double-tap thật → **Phần 3**
- Slime roaming (di chuyển ngẫu nhiên) → **Phần 3**
- SpeechRecognizer + Gemini (chat/function calling) → **Phần 4**
- Bong bóng chat, video biểu cảm, ActionRouter → **Phần 5**
- Tối ưu pin, particle effect → **Phần 5**

## 5 phần đã chia từ 8 giai đoạn gốc
1. **Phần 1 (xong ở đây)**: Giai đoạn 1 — WallpaperService nền tảng, Canvas tĩnh.
2. **Phần 2**: Giai đoạn 2 + 3 — OpenGL/EGL context, tích hợp Cubism SDK, load 3 model.
3. **Phần 3**: Giai đoạn 4 + 5 — Input/double-tap, state machine 6 trạng thái, Slime roaming.
4. **Phần 4**: Giai đoạn 6 — SpeechRecognizer, GeminiClient, route chat thường/function calling.
5. **Phần 5**: Giai đoạn 7 + 8 — Bong bóng chat, ActionRouter cho video/biểu cảm, polish & tối ưu pin.
