# Câu hệ thống MVC — chỉ học một mạch chính

> **Nguồn và phạm vi:** Lý thuyết bám lời dặn bạn chép; source, n², giao thức và demo web do tôi biên soạn. Học một mạch bài 08. Bộ 5 đề có protocol id/inputKey khác, theo đúng đề khi làm. [Bảng nguồn toàn repo](../NGUON_VA_PHAN_BO_SUNG.md).

**Nếu đang làm bộ5 đề Word mới:** mở [MVC theo5 đề luyện](THEO_5_DE_LUYEN.md). Cả5 dùng chung A=start, B=readUTF, C=accept và một sơ đồ; chỉ tình huống xử lý biên thay đổi.


**Phần do tôi bổ sung:** ví dụ n², Job trong RAM/UUID, parser HTTP, HTML, login demo, pool/queue và các giới hạn là lựa chọn minh họa. Chủ đề BO mở Thread gửi TCP tới Worker bám lời dặn bạn cung cấp; source không phải code thầy. [Xem nguồn toàn repo](../NGUON_VA_PHAN_BO_SUNG.md).

**Bắt đầu ở [08_mvc_tcp_worker/CODE_GIAY.md](08_mvc_tcp_worker/CODE_GIAY.md).** Đây là phần chính cần tự viết lại trong phòng thi. Không cần đi tuần tự tất cả thư mục01–08.

**Khi đề khuyết một hàm/module:** đọc [cách xác định hợp đồng và thay theo đề](../06_thiet_ke_va_code_module/VI_DU_HAI_KIEU_DE.md), nhất là mụcC–E. Bản n²/long/Map RAM là ví dụ để hiểu luồng; không phải code chép nguyên xi cho mọi đề. Giữ chữ ký hàm, kiểu/thứ tự dữ liệu và DAO/owner mà đề đã cho.

Theo3 ý thầy bạn vừa bổ sung, bản code giấy đã có cả **Worker chạy độc lập**, **trả View ngay sau khi start việc nền**, và **View tự GET hỏi trạng thái mỗi1s**. Đọc mục2 để thấy Controller/JSP, mục5 để thấy Worker tiếp tục accept và mục8 để phân biệt HTTP timeout với TCP timeout. Job của ví dụ lưu RAM; DAO/DB trong sơ đồ là phần phải thêm nếu đề yêu cầu lưu bền.

## Học gì và code ở đâu?

| Thứ tự | Phải làm được | File cần mở |
|---|---|---|
| 1 | Giải thích request lâu giữ thread, có thể timeout; join ngay vẫn phải chờ | [Lý thuyết ngắn](02_request_xu_ly_lau_hien_tuong/README.md) |
| 2 | Controller gọi submit, trả jobId; request mới hỏi status | [Code Servlet để viết giấy](08_mvc_tcp_worker/CODE_GIAY.md) |
| 3 | BO tạo Job, mở thread, TCP gửi/nhận trong run, lưu DONE/FAILED | [BO.java](08_mvc_tcp_worker/BO.java) |
| 4 | Worker nhận input, gọi Model.solve, trả kết quả TCP | [WorkerServer.java](08_mvc_tcp_worker/WorkerServer.java), [Model.java](08_mvc_tcp_worker/Model.java) |
| 5 | Dữ liệu id/input/state/result riêng cho từng yêu cầu | [Job.java](08_mvc_tcp_worker/Job.java) |
| 6 | Vẽ luồng và deployment: máy Web/Worker, HTTP/TCP, thread ở đâu | [Hai sơ đồ](08_mvc_tcp_worker/README.md) |

Luồng phải thuộc: **Browser → Controller → BO mở thread → TCP Worker → Model.solve → BO lưu result → request GET mới xem kết quả**.

## Vì sao các phần khác chỉ có README?

Đó là các mục giải thích khái niệm, không phải chương trình riêng cần học thêm. Source chính tập trung ở08. Không cần học nhiều hệ thống trùng ý tưởng.

| Phần | Vai trò | Ưu tiên |
|---|---|---|
| 01,02 | MVC và hiện tượng request lâu | Đọc nhanh để trả lời lý thuyết |
| 03,04 | Queue/worker cùng máy và polling HTTP | Bổ trợ nếu hỏi hàng đợi |
| 05,06 | Session/owner và đồng thời | Đọc khi đề có user/quyền/dữ liệu chung |
| 07 | Mẫu trả lời ngắn | Nhắc ý |
| 08 | Source đầy đủ + code giấy + sơ đồ | **Học chính** |
| web-servlet | Servlet/JSP để đối chiếu API | Không cần cài Tomcat trong ngày cuối |

Không cần thuộc phần dựng HTML/View hoặc parser HTTP của demo JDK. Thi Servlet thì dùng doPost/doGet trong CODE_GIAY; BO/Worker giữ ý tưởng. Pool/DB là phần quản lý tải/lưu bền vững, không thay thế luồng cốt lõi.

## Tự kiểm sau45–60 phút

Che tài liệu: viết Controller submit, thân thread BO và Worker handler, rồi vẽ hai sơ đồ. Nói rõ vì sao trả sớm, TCP Client ở BO chứ không phải browser, worker lỗi chuyển FAILED, không tự retry vô hạn. Nếu còn60 phút nữa, đọc phần06 để luyện nhận ra thầy đang yêu cầu code module nào.
