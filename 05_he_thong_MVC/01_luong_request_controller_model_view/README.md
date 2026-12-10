# MVC: request đi qua đâu?

> **Nguồn và phạm vi:** Lý thuyết bám lời dặn bạn chép; source, n², giao thức và demo web do tôi biên soạn. Học một mạch bài 08. Bộ 5 đề có protocol id/inputKey khác, theo đúng đề khi làm. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Ví dụ chuyển PDF: View có form; Controller nhận dữ liệu, kiểm tra session và input; Service điều phối; Model/worker chuyển đổi; Repository lưu job và kết quả; View hiển thị trạng thái. Không phải dự án nào cũng có đủ tên lớp này; vai trò quan trọng hơn tên gọi.

Servlet `doPost` gọi submit, trả 202 + jobId. `doGet` lấy id, đọc trạng thái và trả dữ liệu. JSP hiển thị form và polling. Session lưu userId, không lưu toàn bộ file hoặc kết quả lớn. Không dùng field `currentUser` của servlet vì một servlet phục vụ nhiều request đồng thời.

Đọc source [JobServlet](../web-servlet/src/main/java/vn/ltm/JobServlet.java), [Jobs](../web-servlet/src/main/java/vn/ltm/Jobs.java), [View](../web-servlet/src/main/webapp/index.jsp). Khi viết module Controller, có thể khai báo service đã tồn tại và code riêng nhận input, gọi service, trả response; phải ghi rõ giả định.
