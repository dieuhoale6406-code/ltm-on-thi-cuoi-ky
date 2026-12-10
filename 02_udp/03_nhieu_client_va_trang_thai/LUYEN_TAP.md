# Luyện: Phiên ứng dụng trên UDP

1. Chạy và giải thích toàn bộ lần gửi/nhận: Client tự gửi test, HELLO, xin chao, QUIT; thấy DENY, OK, XIN CHAO, BYE. Đổi sang client khác vẫn phải đăng ký riêng.
2. Không nhìn source, viết lại hai phía trên giấy. Khoanh nơi bị chặn chờ dữ liệu.
3. Đổi trực tiếp đoạn xử lý thành vòng lặp kiểm tra số nguyên tố; nếu bài không có request, thêm request và mô tả thứ tự mới.
4. Tắt một phía bất ngờ: viết cách thoát phiên và giữ server tiếp tục.
5. Tự chấm: đúng socket; đúng peer/port; đúng kiểu dữ liệu; đúng thứ tự; đúng điều kiện dừng; đủ đóng tài nguyên. Mỗi mục một điểm; thiếu mục nào viết lại mục đó.
