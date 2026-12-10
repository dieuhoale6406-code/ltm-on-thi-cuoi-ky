# 06 — Chuyển TCP sang UDP: chỉ là bảng ôn, không phải bài mới

> **Nguồn và phạm vi:** Bảng so sánh do tôi tổng hợp. Không có bộ code mới phải thuộc. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Nguồn:** bảng tôi biên soạn từ hai khung TCP/UDP. Không phải một đề riêng của thầy và không có thêm thuật toán phải thuộc.

## Nhớ 4 thay đổi chính

| Việc | TCP | UDP |
|---|---|---|
| Mở phía Server | `ServerSocket`, rồi `accept()` lấy Socket | `DatagramSocket(5555)` |
| Nhận nội dung | `dis.readUTF()` | `socket.receive(p)`, rồi giải mã đúng `p.getLength()` |
| Gửi nội dung | `dos.writeUTF(...)` | Đổi chuỗi thành byte, đặt vào DatagramPacket, gọi `send(...)` |
| Trả lời ai | Socket của Client đã kết nối | `p.getAddress()` và `p.getPort()` của gói vừa nhận |

**accept chờ kết nối; receive nhận luôn một gói tin.** Hai lệnh không hoàn toàn tương đương. Cả Server và Client UDP đều dùng DatagramSocket; tên gọi thể hiện vai trò.

## Đoạn xử lý nghiệp vụ giữ nguyên

Ví dụ bài in hoa vẫn là `toUpperCase()`. Bài kiểm tra ngày vẫn kiểm tra ngày. Chỉ thay cách đưa dữ liệu vào/ra trước; không tự thêm HELLO, Map hay UUID nếu đề không cần.

So sánh trực tiếp [TCP in hoa](../../01_tcp/02_gui_chuoi_nhan_ket_qua/Server.java) và [UDP in hoa](../02_request_response/Server.java).

## Chỉ bổ sung khi đề yêu cầu

- Nhiều lượt: Client có vòng lặp; UDP không cần accept cho từng lượt.
- Nhớ điểm/lượt của mỗi người: lưu riêng theo định danh người dùng hoặc IP+cổng trong demo.
- Mất gói: chờ timeout rồi thử lại, hoặc bỏ frame theo yêu cầu.
- Ảnh lớn: chia mảnh có chỉ số để ghép; TCP có thể gửi độ dài rồi `readFully`.

Không cần thuộc một bộ giao thức mới chỉ để chuyển bài chuỗi từ TCP sang UDP.
