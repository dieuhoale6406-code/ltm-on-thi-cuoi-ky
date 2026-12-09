# Livestream TCP
Giao thức: client gửi UTF “Please livestream”, nhận UTF “OK”; lặp gửi UTF “Get Video”, nhận int độ dài + byte[] JPEG. Sai handshake trả DENY; IP trong blacklist đóng ngay; client timeout 10s. Server xử lý mỗi client một thread. Không lưu danh sách socket toàn cục nên khi handler kết thúc try sẽ dọn kết nối.

`ScreenFrames` có đúng một producer chụp/nén ảnh chung khoảng 10 FPS, công bố snapshot volatile. Mỗi handler đọc tham chiếu snapshot một lần, tránh lấy độ dài frame A rồi payload frame B. `ScreenView` dùng paintComponent(Graphics); network/decode ngoài EDT, cập nhật ảnh bằng invokeLater. GUI không gọi receive/read trong paint.

Chạy bằng tools/run.ps1 với đường dẫn thư mục này. Cần desktop có thể chụp màn hình; headless không có ảnh. Thử nhiều client, chặn localhost tạm trong BLACKLIST, gửi sai lệnh, tắt client, dừng server. Nguồn ảnh là màn hình thật của máy chạy server.

Giới hạn: read timeout là mỗi thao tác đọc, không phải tổng deadline và không bảo vệ write bị chặn. Snapshot ở RAM; server demo không có xác thực người dùng, TLS hoặc mã hóa video liên frame.
