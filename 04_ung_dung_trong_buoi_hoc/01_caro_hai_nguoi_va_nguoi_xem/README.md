# Caro: hai người đánh, còn lại xem

> **Nguồn và phạm vi:** Chủ đề Caro/người xem có trong buổi 5–6; source console/GUI, lệnh UTF ROLE/BOARD/MOVE và luật 5 quân ở đây do tôi viết lại. Học module kiểm tra nước đi và broadcast; không học thuộc toàn GUI. Protocol khác bộ 5 đề dùng hai int tọa độ. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Có giao diện:** chạy Server rồi2–3 cửa sổ [ClientGUI.java](ClientGUI.java), cổng4567. Client.java vẫn là bản console cũ. Mở [bản ngắn cần thuộc](../00_BAN_NGAN_CAN_THUOC.md) trước nếu muốn học nhanh phần mạng và luật đi.
Mở server rồi ba client bằng tools/run.ps1. Hai client đầu nhận ROLE 1/2, client thứ ba ROLE 0. Nhập MOVE 0 0 ở X rồi MOVE 1 0 ở O. Thử xem gửi nước đi, đánh sai lượt, ngoài bàn, ô đã có quân: phải bị từ chối. Kết nối sau nhận BOARD snapshot trước khi nhận nước mới.

Trạng thái server là nguồn đúng: board, turn, role. `CaroRoom.move` synchronized toàn bước kiểm tra + cập nhật; server không tin role client gửi. Win kiểm tra bốn hướng, từ 5 quân liên tiếp thắng (luật giản lược, không xét chặn hai đầu). Người chơi rời đi sẽ trống slot; người mới có thể nhận slot đó và nhận lại bàn hiện có. Chưa có reset ván và tự chuyển người xem thành người chơi.

Helper [CaroRoom ngay tại bài](CaroRoom.java) chứa module quan trọng cần học. Broadcast đồng bộ trong khóa giúp source ngắn và thứ tự nhất quán, nhưng client chậm có thể giữ cả phòng: hệ thống thật nên queue output riêng/giới hạn thời gian gửi và ngắt client chậm. Không gọi đây là server chịu tải lớn.


Bản đơn giản: main/run trong Server.java chứa trực tiếp TCP nhận lệnh/gửi phản hồi. Client.java có toàn bộ gửi bàn phím/nhận thông điệp trong main và run của thread nhận. Không gọi CaroConnection. CaroRoom.java ở cùng thư mục giữ luật và khóa của phòng.
