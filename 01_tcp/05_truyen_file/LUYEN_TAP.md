# Luyện: Truyền file nhị phân

1. Chạy và giải thích toàn bộ lần gửi/nhận: Server cần tham số file, client nhận đường dẫn đích tùy chọn. File rỗng có độ dài 0 vẫn đúng. So hash SHA256 nguồn/đích. Mất kết nối giữa file phải báo thiếu dữ liệu.
2. Không nhìn source, viết lại hai phía trên giấy. Khoanh nơi bị chặn chờ dữ liệu.
3. Đổi trực tiếp đoạn xử lý thành vòng lặp kiểm tra số nguyên tố; nếu bài không có request, thêm request và mô tả thứ tự mới.
4. Tắt một phía bất ngờ: viết cách thoát phiên và giữ server tiếp tục.
5. Tự chấm: đúng socket; đúng peer/port; đúng kiểu dữ liệu; đúng thứ tự; đúng điều kiện dừng; đủ đóng tài nguyên. Mỗi mục một điểm; thiếu mục nào viết lại mục đó.
