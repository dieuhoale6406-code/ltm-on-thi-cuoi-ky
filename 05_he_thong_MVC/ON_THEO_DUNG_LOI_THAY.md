# Với hai lời dặn này, ôn gì trong ngày cuối?

**Ôn một kiến trúc chung: Controller → BO.submit/queue → BO Thread đã chạy → TCP Client → WorkerServer → Model.solve → trả kết quả → lưu job → request mới xem kết quả.** Học một worker trước, rồi start thêm BO(host2,port2) một lần nếu có thêm máy Worker.

## Bắt buộc trong60–90 phút

1. 10 phút: nói được vì sao gọi solve đồng bộ có thể timeout, và vì sao chỉ tạo thread rồi join chưa giải quyết.
2. 10 phút: vẽ luồng xử lý submit và lấy kết quả trong [ví dụ](08_mvc_tcp_worker/README.md).
3. 20 phút: tự viết submit7dòng enqueue và run20dòng lấy queue/gửi TCP; không nhìn đáp án.
4. 15 phút: viết lại đoạn TCP trong BO và WorkerServer, đúng cặp writeLong/readLong ở cả hai chiều.
5. 10 phút: vẽ Web Server ở máyA, worker ở máyB/C, cổng/IP và các thread nằm ở đâu.
6. 10 phút: viết Controller submit/status; nhắc owner nếu đề có tài khoản.
7. 10 phút: tự giải thích worker chết, timeout, jobId/kết quả và giới hạn tải.

## Học thêm khi còn thời gian

- Pool và bounded queue là cách quản lý tải tốt hơn tạo thread không giới hạn; không cần thay đổi protocol TCP.
- Bản chính dùng nhiều BO Thread cùng lấy một queue; không học bộ chọn luân phiên nếu đề không hỏi.
- Muốn việc sống qua restart mới thêm DB/durable queue. Không cần Redis/Kafka để trả lời phần cốt lõi.
- Servlet/JSP chỉ là adapter MVC: Controller nhận input/trả response, BO và TCP giữ nguyên. Không dành thời gian thuộc HTML.

## Mẫu trình bày khi gặp câu hệ thống

**Hiện tượng:** thread request bị giữ lâu, có thể timeout và cạn tài nguyên khi tải tăng.

**Thiết kế:** trả jobId sớm; thread nền trong BO gửi việc sang Worker TCP Server; worker xử lý; BO lưu trạng thái/kết quả; request sau tra cứu.

**Code:** module thầy hỏi, ưu tiên cho thấy start(), không join(), stream đúng thứ tự, close và trạng thái job.

**Triển khai:** Browser–HTTP–Web Server; Web Server–TCP–Worker1/2. Worker là tiến trình trên máy con, không phải chỉ tên một Thread trong Web Server.

**Giới hạn:** chuyển máy không tự chia nhỏ một phép tính; timeout không tự hủy công việc; kết quả RAM mất khi restart. Nêu thêm owner và idempotency đúng khi đề yêu cầu.
