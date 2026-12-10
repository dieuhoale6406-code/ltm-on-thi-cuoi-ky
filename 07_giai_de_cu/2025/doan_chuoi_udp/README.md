# Đoán chuỗi UDP — bản ngắn theo TCP05/2025

**Mở [CODE_TAY.md](CODE_TAY.md) trước:** có nguyên Server, Client cơ bản, ClientGoiY và giải thích chỗ đổi từ TCP. Source thực tế đã đồng bộ bản này.

[Server.java](Server.java) · [Client.java](Client.java) · [ClientGoiY.java](ClientGoiY.java) · [TCP cùng bài](../doan_chuoi/README.md).

**Nguồn:** biến thể tôi tự viết từ đề TCP; câu2 đề gốc hỏi mô tả chuyển UDP, không có căn cứ coi là đề UDP riêng hoặc đáp án thầy. [Bảng nguồn](../../../NGUON_VA_PHAN_BO_SUNG.md).

## Khác TCP cần thuộc

| TCP | UDP |
|---|---|
| ServerSocket.accept, Socket mỗi Client | Một DatagramSocket nhận gói |
| Handler giữ x riêng theo kết nối | Map IP+cổng→x, giữ suốt ván |
| readUTF/writeUTF, flush | receive/giải mã UTF-8, mã hóa/send; không flush |
| Trả qua Socket | Trả p.getAddress()/p.getPort() |
| Close khi thắng | Gửi chúc mừng rồi xóa trạng thái peer |

Client giữ một socket cả ván. Gói đầu vừa tạo x vừa là lượt đoán, không thêm HELLO. x dài30 chữ cái, y sai định dạng Server báo; dấu >/< là y so với x. Bản gợi ý giữ nhập tay hoặc Enter, không BigInteger; cần phần này nếu đáp ứng đầy đủ phần gợi ý của đề.

Client UDP connect chỉ gắn đích/lọc nguồn, không bắt tay hay đảm bảo như TCP. Vì vậy packet gửi không cần lặp địa chỉ. Muốn theo mẫu UDP cơ bản có thể bỏ connect và ghi IP/port trong mỗi packet gửi.

## Giới hạn của bản học nhanh

Mỗi Client gửi một lượt rồi chờ đáp; y tối đa2048byte; timeout1s thì kết thúc, không retry. Map RAM chưa hết hạn phiên; UDP không báo EOF khi Client tắt. Khi cần retry/chống nhầm lượt phải thêm sessionId/requestId và lưu phản hồi cuối, không đổi x theo từng gói.

## Mô tả chuyển UDP để viết câu2

Thay Socket/ServerSocket và stream bằng DatagramSocket/DatagramPacket. Client mã hóa y UTF-8, Server nhận đúng getLength, so sánh rồi gửi về IP/cổng nguồn. Server lưu x theo IP+cổng từng Client, tạo một lần và giữ qua các lượt. Client giữ socket suốt ván. UDP có thể mất/trễ/trùng nên cần timeout; nếu gửi lại phải có mã phiên/lượt tránh xử lý nhầm.

## Hướng dẫn chạy nếu tự muốn thử

~~~powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi_udp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi_udp -Main Client
~~~

Đổi Client thành ClientGoiY nếu cần gợi ý. Tôi không chạy/biên dịch trong lần sửa này.
