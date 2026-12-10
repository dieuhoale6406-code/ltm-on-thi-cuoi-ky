# Đề 2024: livestream hai giao thức

> **Nguồn và phạm vi:** Lời giải viết lại theo dạng livestream UDP tháng5/TCP tháng12 trong đề 2024. Source chia sẻ với các ví dụ màn hình; header/cache/TTL và cấu hình không phải nguyên văn đề. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Tháng5: [UDP Server](livestream_udp/Server.java), [Client](livestream_udp/Client.java). “Xin phep xem livestream” →“Dong y”; sau đó “Nhan hinh anh” →ảnh. Chưa đăng ký thì không gửi ảnh; tối ưu capture dùng chung. Demo dùng IP+port thay vì chỉ IP, cần nêu khi đề yêu cầu IP.

Tháng12: [TCP Server](livestream_tcp/Server.java), [Client](livestream_tcp/Client.java). “Please livestream” →“OK”; “Get Video” →int length+JPEG. Blacklist trước phục vụ; timeout10s; remove/close khi lỗi. Producer chụp/nén một lần cho nhiều client; lấy nguyên snapshot.

Ca kiểm tra bắt buộc tự kể: hợp lệ; sai handshake; chưa xin phép; IP bị chặn; timeout; client rời bất ngờ; nhiều client; ảnh lớn; thiếu/trùng/sai thứ tự gói UDP. Chuyển giao thức phải đổi framing và quản lý peer, không chỉ tên lớp.

Câu MVC/request lâu: phần05. Khi code GUI, network thread riêng, paint chỉ vẽ ảnh đã có; không chặn EDT.
