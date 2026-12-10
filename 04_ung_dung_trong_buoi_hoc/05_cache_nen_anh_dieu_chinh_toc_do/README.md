# Cache, nén và điều chỉnh tốc độ

> **Nguồn và phạm vi:** Cache/chụp chung liên quan buổi 7–8; AdaptiveDemo và số băng thông/fps do tôi tự giả định. Bổ trợ, không có thuật toán tự đo mạng. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Source [AdaptiveDemo.java](AdaptiveDemo.java) viết toàn bộ chọn ảnh lớn/nhỏ trong main: nếu số byte ảnh lớn <= băng thông/fps thì gửi ảnh lớn, ngược lại gửi ảnh nhỏ. Đây là băng thông giả định, chưa tự đo mạng.

Xem lớp ChupManHinh trong [Server TCP](../03_chia_se_man_hinh_TCP/Server.java) và [Server UDP](../04_chia_se_man_hinh_UDP/Server.java): chụp/nén trực tiếp trong run của một producer dùng chung. Không chụp lại theo từng client.

Cache giảm số lần capture/nén, vẫn cần cập nhật định kỳ. GiảmFPS, độ phân giải hoặc chất lượngJPEG giảm băng thông nhưng giảm độ mượt/độ nét. Client chậm nên nhận frame mới thay vì queue ảnh cũ vô hạn. Giữ byte[] snapshot nguyên vẹn cho mỗi lần gửi. Nếu đề yêu cầu tự thích nghi: đo byte/thời gian rồi đổi chất lượng, tránh tự chụp riêng từng client.
