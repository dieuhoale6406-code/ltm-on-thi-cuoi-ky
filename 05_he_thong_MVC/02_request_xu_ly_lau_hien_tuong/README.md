# Hàm model chạy vài phút: chuyện gì xảy ra?
Nếu gọi đồng bộ, thread xử lý request bị giữ đến khi solve xong. Browser/proxy/server có thể hết thời gian đợi; người dùng thấy chờ lâu hoặc lỗi timeout. Timeout ở client không mặc nhiên hủy việc ở server. Khi nhiều người gửi, thread pool, CPU, RAM hoặc kết nối DB có thể cạn tùy công việc giữ tài nguyên nào; không khẳng định cả server luôn treo.

Không thể bảo đảm tránh timeout chỉ bằng tăng timeout, sleep, hoặc tạo thread rồi join. Tăng timeout có thể phù hợp tác vụ ngắn có giới hạn, nhưng vẫn giữ tài nguyên lâu. Không chia sẻ request/response cho worker dùng sau khi doPost đã trả về.

Cải thiện: validate và chép input cần thiết, tạo Job với owner/id, enqueue hữu hạn, trả xác nhận ngay. Worker cập nhật trạng thái/result; client polling có khoảng nghỉ. Công việc CPU-heavy vẫn tốn CPU dù dùng thread; cần giới hạn song song, tối ưu thuật toán hoặc worker riêng. Nếu cần sống qua restart, lưu queue/job/output vào kho bền vững; demo RAM không làm điều đó.
