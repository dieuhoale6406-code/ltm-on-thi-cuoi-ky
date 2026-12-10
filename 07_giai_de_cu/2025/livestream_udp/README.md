# Livestream UDP — chuyển từ đề TCP 12/2025

**Nguồn:** biến thể tôi viết lại từ yêu cầu chuyển giao thức của đề12/2025, dùng bộ ghép ảnh UDP đã có trong repo. Đề chỉ yêu cầu **mô tả và ưu/nhược, không cần code UDP**. Source này để học thêm, không phải một đề UDP12/2025 riêng. [Nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

[Server.java](Server.java) · [Client.java](Client.java) · [TCP cùng đề](../livestream_tcp/README.md).

Giữ đúng các chuỗi `Please livestream` → `OK`, `Get Video` → các mảnh ảnh; giữ blacklist hai IP của đề và một thread chụp/nén dùng chung. Bản UDP năm2024 dùng chuỗi khác theo đề2024; không ghép Client2024 với Server của thư mục này.

## Phần cần học trước

1. UDP không có accept/Socket riêng: nhận packet và trả về IP/cổng người gửi.
2. Lưu IP+cổng đã xin phép để chỉ gửi ảnh sau handshake. Bị blacklist thì bỏ gói; Client không thấy phản hồi sẽ timeout.
3. Một ảnh JPEG lớn phải chia mảnh; mỗi mảnh có frameId, length, index, count.
4. Ghép vào index*1000, bỏ trùng, đủ mới hiển thị; thiếu/quá hạn thì bỏ frame để tránh chờ ảnh cũ mãi.
5. Client dùng network thread riêng; paint chỉ vẽ ảnh hoàn chỉnh.

## Header do bản ôn chọn

20 byte = long frameId8 + int length4 + int index4 + int count4. Payload tối đa1000 byte. Đề12/2025 không chỉ định định dạng này. Nếu đề cho header16 byte thì theo đề; không trộn hai giao thức.

TTL30s, tối đa1000 peer, resize640×360, frame deadline1s, kiểm tra10s không có ảnh đủ là các chi tiết của bản demo, không phải yêu cầu thêm từ thầy. Chỉ cần thuộc luồng và module đề hỏi, không thuộc toàn bộ Swing.

## Ưu/nhược để trả lời câu2

- Ưu: không thiết lập kết nối TCP; ứng dụng có thể bỏ ảnh cũ/thiếu để ưu tiên ảnh mới và độ trễ thấp, thay vì chờ truyền lại mọi byte.
- Nhược: không tự bảo đảm gói đến, thứ tự hoặc không trùng; phải tự chia/ghép và quản lý trạng thái. Mất gói có thể làm bỏ cả frame; không khẳng định UDP luôn nhanh hơn TCP.
- TCP thuận tiện khi cần nhận đủ ảnh theo thứ tự, nhưng mất gói có thể làm các byte/ảnh tiếp theo phải chờ phần thiếu được truyền lại.

UDP không biết ngay một Client đã tắt. Bản demo hết hạn quyền sau30s không có yêu cầu, thay cho việc phát hiện TCP EOF; không hứa phát hiện ngắt ngay lập tức.

## Chạy nếu muốn

```powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_udp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_udp -Main Client
```

Chưa biên dịch/chạy GUI hoặc mạng. [Khung chia/ghép gói đơn giản](../../../02_udp/05_danh_so_chia_ghep_goi/README.md) là bước học trước source GUI này.
