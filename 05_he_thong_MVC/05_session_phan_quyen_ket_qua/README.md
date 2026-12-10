# Session và phân quyền kết quả

> **Nguồn và phạm vi:** Hướng dẫn session/owner tôi biên soạn cho trường hợp đề có nhiều người dùng. Chỉ bổ sung khi đề yêu cầu tài khoản/quyền; không mặc định cần login trong mọi bài MVC. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Source thật: [LoginServlet](../web-servlet/src/main/java/vn/ltm/LoginServlet.java) và [JobServlet](../web-servlet/src/main/java/vn/ltm/JobServlet.java).

Sau đăng nhập, session chứa user. Submit lấy owner từ session phía server, không tin userId gửi từ form. Khi GET job, chỉ trả nếu job.owner bằng user trong session. Biết hoặc đoán được jobId không đồng nghĩa có quyền xem. UUID khó đoán không thay thế kiểm tra quyền.

Không có session → 401. ID thiếu → 400. Job không tồn tại hoặc thuộc người khác → 404 để tránh lộ sự tồn tại. `getSession(false)` không tự tạo phiên cho người chưa đăng nhập. Login demo xóa session cũ rồi tạo mới.

Tài khoản alice/demo và bob/demo chỉ để học cách nối session, không phải hệ thống mật khẩu thật. Bản triển khai thật cần xác thực bằng DB/password hash, HTTPS, chống CSRF cho request thay đổi dữ liệu và giới hạn upload. Không đưa các phần đó vào đáp án nếu đề chỉ hỏi worker; nêu khi được hỏi hệ thống hoàn chỉnh.
