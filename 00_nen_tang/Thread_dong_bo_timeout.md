# Luồng, khóa và timeout — P1
Một server tuần tự chờ client A thì client B có thể phải đợi. Tách mỗi socket vào handler giúp vòng accept tiếp tục. Một thread/client dễ viết tay nhưng khi tải lớn cần pool hữu hạn và cơ chế từ chối khi đầy.

Race condition: hai thread cùng thấy ô còn trống rồi cùng ghi vào. Khóa toàn bộ bước kiểm tra + cập nhật bằng `synchronized(lock)`. Collection thread-safe không làm cả chuỗi thao tác trở thành nguyên tử. `volatile` giúp công bố giá trị giữa các luồng, không làm `counter++` nguyên tử.

`socket.connect(address,3000)` giới hạn đợi kết nối. `socket.setSoTimeout(10000)` giới hạn một lần đọc bị chặn; không tự giới hạn toàn bộ tác vụ và không phải write timeout. UDP `setSoTimeout` áp dụng `receive`. `accept()` có timeout riêng trên `ServerSocket`.

EOF hoặc IOException: thoát handler, đóng tài nguyên, loại khỏi danh sách. Không bắt lỗi rồi quay vòng đọc mãi trên kết nối đã chết. Timeout chưa chứng minh server chưa xử lý request: gửi lại phải xét idempotency/requestId.

Deadlock thường do hai luồng giữ hai khóa theo thứ tự ngược nhau. Tránh giữ khóa trong lúc làm việc lâu hoặc I/O có thể chặn; mẫu caro giản lược có giới hạn này, xem ghi chú bài.
