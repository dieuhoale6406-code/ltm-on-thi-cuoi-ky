# Phòng chơi

> **Nguồn và phạm vi:** Chủ đề phòng có trong buổi 6; CREATE/JOIN/WATCH, Map phòng và giới hạn 100 phòng là thiết kế minh họa của tôi. Chỉ ôn khi đề có phòng; không bắt buộc cho TCP cơ bản. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Lệnh đầu: CREATE p1, JOIN p1 hoặc WATCH p1. Chạy client mặc định tạo p1; client khác truyền JOIN p1 hoặc WATCH p1. Ví dụ trong PowerShell trực tiếp sau biên dịch: `java -cp build/04_ung_dung_trong_buoi_hoc_02_tao_tham_gia_phong Client JOIN p1`.

Map roomId → CaroRoom. `putIfAbsent` tránh tạo trùng. Mỗi phòng có board/turn/danh sách client riêng; khóa mỗi phòng để hai phòng không chặn nhau về nghiệp vụ. JOIN vào phòng đủ hai người trở thành người xem; WATCH luôn là người xem. Giới hạn 100 phòng, chưa tự xóa phòng trống; restart xóa RAM.

Luyện: tạo p1/p2 và xác nhận nước ở p1 không xuất hiện ở p2. Tạo trùng bị ERROR, JOIN phòng chưa có bị ERROR. Code thiết kế từ đề: xác định Room, PlayerSession, GameState, command và response trước khi viết server.


Bản đơn giản: main/run trong Server.java chứa trực tiếp TCP nhận lệnh/gửi phản hồi. Client.java có toàn bộ gửi bàn phím/nhận thông điệp trong main và run của thread nhận. Không gọi CaroConnection. CaroRoom.java ở cùng thư mục giữ luật và khóa của phòng.
