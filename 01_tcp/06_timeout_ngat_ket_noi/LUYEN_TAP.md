# Luyện: Timeout và dọn kết nối

1. Chạy và giải thích toàn bộ lần gửi/nhận: Server 0 → OK. Server 1500 → client TIMEOUT. Chạy client khi chưa có server → lỗi kết nối. Read timeout không phải giới hạn thời gian chạy solve.
2. Không nhìn source, viết lại hai phía trên giấy. Khoanh nơi bị chặn chờ dữ liệu.
3. Đổi trực tiếp đoạn xử lý thành vòng lặp kiểm tra số nguyên tố; nếu bài không có request, thêm request và mô tả thứ tự mới.
4. Tắt một phía bất ngờ: viết cách thoát phiên và giữ server tiếp tục.
5. Tự chấm: đúng socket; đúng peer/port; đúng kiểu dữ liệu; đúng thứ tự; đúng điều kiện dừng; đủ đóng tài nguyên. Mỗi mục một điểm; thiếu mục nào viết lại mục đó.
