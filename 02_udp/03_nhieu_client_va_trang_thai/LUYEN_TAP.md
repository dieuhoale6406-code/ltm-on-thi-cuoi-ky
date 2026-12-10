# Tự kiểm tra — nhiều Client UDP

1. Chỉ dòng nào giúp Server biết người vừa gửi? Vì sao không cần accept?
2. Hai Client cùng máy khác nhau ở thông tin nào? Đáp án: cổng nguồn.
3. Đổi in hoa thành trả lại nguyên chuỗi, giữ nguyên cách gửi/nhận.
4. Gõ QUIT ở A: Server và B có dừng không? Vì sao? Đáp án: không; A chỉ thoát cục bộ.
5. Khi nào mới cần Map? Đáp án: khi phải nhớ riêng trạng thái của từng Client.
6. Bản nhiều Thread đặt receive ở đâu? Đáp án: main; xử lý/send trong run của Thread mới.
7. Một Client gửi3 gói có cố định một Thread không? Đáp án: không; bản này có thể tạo3 Thread.
8. Vì sao tạo p/buffer mới mỗi lượt? Đáp án: Thread cũ có thể còn đọc gói trước, không được để main ghi đè dữ liệu đó.
9. Thread phụ có được close DatagramSocket chung khi xong không? Đáp án: không; main và các Thread khác còn dùng socket.
10. Dòng sleep có bắt buộc không? Đáp án: không; chỉ giả lập việc lâu để giải thích khác biệt.
