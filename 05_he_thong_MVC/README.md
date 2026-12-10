# MVC — học bằng đề khuyết một module

**Mở [luyen-dien-module.html](luyen-dien-module.html) trước.** Nhấp đúp file để học offline; không cần Java, Tomcat hay chạy server. Trang chỉ hiện một bài mỗi lần, cho sẵn khung rồi để trống đúng một module.

Các bài do tôi biên soạn theo ba ý thầy bạn nhấn mạnh, không phải đề thi chính thức: **Worker độc lập; POST trả View sớm; View định kỳ GET xem kết quả.** [Nguồn toàn repo](../NGUON_VA_PHAN_BO_SUNG.md).

## Chỉ học 5 bài trước — khoảng 30 phút

| Bài | Module cần điền | Ý cần hiểu |
|---|---|---|
| 1 | Worker.run | Nhận → solve → gửi; Server vẫn accept việc khác |
| 2 | Thread nền trong BO.submit | Gửi TCP/chờ kết quả ở nền; submit trả Job sớm |
| 3 | Controller POST | Nộp việc một lần, trả View ngay |
| 4 | Controller GET | Chỉ tìm Job đã có, không chạy lại solve |
| 5 | View JSP | GET theo id mỗi1s; DONE/FAILED thì dừng |

**Job và Model đều được cho sẵn trên trang**, cùng chữ ký BO và protocol long → long. Bạn chỉ đọc phần “Đề cho sẵn”, không tự nghĩ entity hoặc viết cả project. Mỗi module thiếu khoảng4–20 dòng. Có gợi ý, đáp án mẫu, lý do và checklist để tự so sánh; nháp/tự đánh dấu lưu riêng trên trình duyệt. Trang không tự kết luận code đúng/sai và không biên dịch Java.

Đọc đề → tự điền → đối chiếu → che đáp án và viết lại. Nếu muốn viết giấy, nút “In đề bài này” chỉ in khung và vùng trống, không in đáp án. Phần cuối trang có luồng/deployment để vẽ lại.

## Tài liệu tra cứu — chưa cần đọc hết

- [CODE_GIAY đầy đủ](08_mvc_tcp_worker/CODE_GIAY.md): tra module khi cần, không học thuộc cả file trước.
- [Nguồn Java đầy đủ và hướng dẫn IDE](08_mvc_tcp_worker/README.md): đọc sau khi hiểu5 bài.
- [Bộ5 đề Word](THEO_5_DE_LUYEN.md): dùng UTF id/inputKey/resultKey theo đúng đề, khác ví dụ số của bài luyện này.
- [Đổi module theo hợp đồng đề](../06_thiet_ke_va_code_module/VI_DU_HAI_KIEU_DE.md): đọc khi đề đổi kiểu dữ liệu/DAO/account.
- Các thư mục01–07 và [web-servlet](web-servlet/README.md) là phần giải thích/bổ trợ. Không cần đi tuần tự hoặc thuộc mọi demo.

Đề thật có queue/DAO/account thì phải dùng đúng các thành phần đề cho. 5 bài ngắn ở đây cố định một trường hợp để học luồng cốt lõi, không phải mã dùng nguyên xi cho mọi đề.
