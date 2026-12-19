# FAMILY DYNASTY — Milestone 1 (Nền móng)

Đã có (viết xong, CHƯA được biên dịch/chạy thử trong môi trường tạo mã): đăng nhập mẫu (local), tạo nhân vật tuổi 20,
cây gia phả (vòng tròn chân dung, đường nối, zoom/pan, tìm kiếm, chạm mở hồ sơ), hồ sơ nhân vật, lưu local tự động,
unit test (tuổi, giai đoạn, bố cục cây), CI GitHub Actions.

Chưa có: Firebase, cửa hàng/thanh toán, Admin, mô phỏng thời gian, sự kiện (các milestone sau). Chân dung hiện là hình vẽ
tạm bằng code; icon app dùng mặc định.

## Build APK bằng GitHub (không cần máy tính)
1. Tạo repo GitHub mới, tải toàn bộ file trong ZIP này lên (giữ cả thư mục `.github`).
2. Vào tab Actions → "Android CI" → chạy (hoặc tự chạy sau khi upload).
3. Chạy xong, mở lần chạy đó → mục Artifacts → tải `family-dynasty-debug-apk` → cài file .apk.
Nếu build lỗi: gửi lại log lỗi để sửa.

Không đưa keystore, google-services.json hay khóa bí mật vào repo (đã có trong .gitignore).
