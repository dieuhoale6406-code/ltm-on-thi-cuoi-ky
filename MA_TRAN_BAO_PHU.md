# Ma trận bao phủ theo nguồn đã cung cấp

> **Tài liệu biên soạn:** Ví dụ, lịch học, câu luyện và đáp án ở đây do tôi tổng hợp/soạn để ôn; không phải nguyên văn đề thi hay thông báo thầy. [Nguồn và phần bổ sung](NGUON_VA_PHAN_BO_SUNG.md).

Cập nhật lời dặn bổ sung: **BO mở thread nền, TCP Client phân việc sang máy con Worker, vẽ luồng và deployment** → [MVC_TCP_Worker](05_he_thong_MVC/08_mvc_tcp_worker/README.md), source đầy đủ8 lớp và [code giấy](05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md), mứcP1.
| Nội dung | Nguồn đối chiếu | Nơi học/source | Mức |
|---|---|---|---|
| Client/server, tầng ứng dụng/giao vận | Sheet buổi2 | 00_nen_tang; phụ lục HTTP bên dưới |P1/P2|
| DNS/InetAddress, DateTime | Code buổi3 | TCP01; phụ lục |P1|
| TCP request/response, nhiều lượt, thread | Đề2021–2025 | TCP02–04 |P1|
| Gửi file, buffer/cache | Buổi4 | TCP05 |P1|
| Caro, spectator, phòng | Buổi5–6 | 04 ứng dụng01–02 |P2|
| Chụp, nén, cache, client chậm | Buổi7–8 | 04 ứng dụng03/05 |P2|
| UDP gửi/nhận, in hoa và tính chất | File buổi9 được cung cấp | UDP01–02; UDP03–04 là ví dụ bổ sung của tôi |P1/P2|
| Chia ảnh UDP | File buổi11 được cung cấp; đề luyện02 | UDP05/ứng dụng04 là bản tôi biên soạn, header20 byte; khác header16 byte đề luyện |P2|
| Ngày+7, ngày nguyên tố | Đề2021/2022 | Giải đề2021/2022 |P2|
| Modulo,10 lượt, phản hồi1s | Đề2023 | Giải đề2023 + helper |P3|
| Xin phép livestream UDP | Đề05/2024 | Giải đề2024 |P2|
| Blacklist, timeout10s, cleanup | Đề12/2024,12/2025 | Màn hìnhTCP; giải đề |P2|
| Đoán chuỗi/gợi ý | Đề05/2025 | Giải đề2025/doan_chuoi |P3|
| Request lâu, trích code ngắn | Đề2021,2023,05/2024,12/2024,05/2025 | 05_MVC |P1|
| Session, quyền, BO/DAO/Bean, JSP | Câu project/slide | MVC web-servlet; thiết kế |P1/P2|
| Thiết kế↔code module | Thông báo ôn thi hiện tại | 06 thiết kế |P1|
| Tự viết, đề thử, chẩn đoán | Biên soạn luyện tập | 08 + on-luyen.html |P1|

Các bản đề trùng câu hỏi được gom theo dạng, không nhân số bài cần học. Nội dung ngoài phạm vi ôn hiện tại trong slide đọc như bổ trợ; không coi mọi trang slide đều là một dạng code chắc chắn ra thi.

## Phụ lục mạng Java/HTTP tối thiểu
DNS: `InetAddress.getByName(host).getHostAddress()`, có thể lỗi UnknownHostException. HTTP qua TCP cần gửi đúng văn bản HTTP, không writeUTF. Ví dụ source [HttpRaw.java](00_nen_tang/HttpRaw.java) dùng HTTP port80, GET/Host/Connection:close và dòng trống. HTTPS cần TLS (SSLSocket/HTTP client), không gửi HTTP thô vào443 rồi đợi HTML. Đọc cả header/body bằng readLine trong ví dụ chỉ là quan sát text, không phải bộ phân tích HTTP tổng quát (chunked/binary/encoding).
