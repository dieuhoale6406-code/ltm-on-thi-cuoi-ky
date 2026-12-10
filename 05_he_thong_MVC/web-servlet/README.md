# Servlet/JSP MVC: bản tham khảo chạy trên container

> **Nguồn và phạm vi:** Dự án Servlet/JSP và login alice/bob do tôi tự thêm để đối chiếu API. Bổ trợ; không cần cài Tomcat, Maven hay học thuộc dự án này trong một ngày. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Java 17+, Maven, Tomcat 9 (javax.servlet). Chạy `mvn package` tại thư mục này, deploy target/on-thi-1.0.war vào webapps, mở /on-thi-1.0/index.jsp. Tomcat 10+ chuyển sang jakarta.servlet nên không chạy nguyên imports javax; đừng trộn hai namespace.

Đăng nhập alice/demo, submit một chuỗi; nhận QUEUED/RUNNING rồi DONE. Đăng nhập bob ở browser khác và thử GET jobs?id=id-của-alice: phải 404. Chưa login trả 401. Submit ồ ạt khi worker bận có thể trả503. Nếu không có Maven/Tomcat, học bản Java thuần/HTTP trước, không mất thời gian cài trong ngày cuối.

App listener tạo một Jobs/service cho toàn ứng dụng, hủy pool khi undeploy. Controller không tạo pool mới cho từng request. View dùng textContent khi hiển thị kết quả để không diễn giải HTML đầu vào. Kết quả và phiên chỉ là demo RAM, mật khẩu demo cố định.

Mức kiểm tra thực tế của bản này được ghi trong KIEM_THU.md ở gốc repo; không suy từ việc biên dịch Java thuần ra đã deploy Servlet thành công.
