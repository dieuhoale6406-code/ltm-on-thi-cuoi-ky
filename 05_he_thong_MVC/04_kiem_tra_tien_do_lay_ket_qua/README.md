# Polling bằng request mới

> **Nguồn và phạm vi:** Demo HTTP polling do tôi bổ sung, dùng JobService của mục 03. Bổ trợ; không phải hệ thống MVC thứ hai bắt buộc phải thuộc. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Chạy Server và Client tại thư mục này bằng tools/run.ps1. HTTP demo dùng user alice cố định để minh họa giao thức; bản session ở web-servlet.

POST /jobs với nội dung → 202 Accepted, body jobId, header Location /jobs/id. GET Location → QUEUED hoặc RUNNING; sau đó DONE + kết quả, hoặc FAILED. Request GET ngắn, không giữ socket HTTP chờ solve vài phút. Client chờ 300ms giữa các lần hỏi và giới hạn lượt hỏi.

Không tìm thấy hoặc không thuộc owner: 404; thiếu đăng nhập ở bản Servlet: 401; input sai: 400; quá lớn: 413 ở demo HTTP; quá tải: 503. 202 nghĩa đã nhận xử lý, chưa nghĩa thành công. 200 cho endpoint trạng thái có thể kèm trạng thái nghiệp vụ FAILED.

Đóng tab hoặc dừng polling không tự hủy job. Muốn cancel phải thiết kế endpoint, quyền sở hữu và cơ chế hủy hợp tác. Poll quá nhanh tăng tải; có thể dùng backoff, SSE/WebSocket nếu đề yêu cầu push, nhưng không cần thêm vào bài viết tay cơ bản.
