# Đoán chuỗi UDP — biến thể từ đề TCP 05/2025

**Nguồn:** tôi chuyển từ yêu cầu đề TCP để bạn luyện so sánh. Đề gốc câu2 chỉ yêu cầu mô tả chuyển UDP; không có căn cứ nói đây là một đề UDP riêng thầy đã ra. [Nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

[Server.java](Server.java) · [Client.java cơ bản](Client.java) · [ClientGoiY.java có gợi ý](ClientGoiY.java) · [TCP cùng bài](../doan_chuoi/README.md).

## Khác TCP đúng chỗ nào?

| TCP | UDP |
|---|---|
| Mỗi kết nối có một handler giữ secret | Map IP+cổng → secret |
| readUTF/writeUTF | receive → giải mã UTF-8; mã hóa UTF-8 → send |
| Trả qua Socket của Client | Trả về p.getAddress()/p.getPort() |
| Close kết nối khi thắng | Gửi câu chúc mừng rồi xóa trạng thái của peer |

Gói đầu của Client vừa tạo x vừa được xử lý như một lần đoán; **không thêm HELLO**. Những lần tiếp theo của cùng socket phải dùng x đã lưu, không tạo lại x. Một ServerSocket không cần thiết ở UDP. Server xử lý ngắn tuần tự, không bắt buộc mở Thread cho từng gói.

Client giữ **một DatagramSocket suốt ván** để cổng nguồn không đổi. Client.java chỉ nhập/gửi/nhận, ngắn như bản TCP cơ bản. ClientGoiY.java có nhập tay/Enter dùng gợi ý và cách cập nhật khoảng tìm giống bản TCP có gợi ý. Chuỗi bí mật vẫn30 chữ cái; phản hồi và cách so sánh giữ nguyên đề.

## Giả định của bản học nhanh

- Mỗi Client chỉ chờ một request, không tự gửi lại; mỗi chuỗi tối đa2048 byte trong demo. Trong ClientGoiY, nhấn Enter dùng gợi ý sẽ gửi đúng30 byte ASCII.
- Sau1s chưa nhận được gói thì Client dừng. UDP có thể mất/trễ/trùng gói; timeout không chứng minh Server chưa xử lý. Bản này giả định chỉ Server của bài gửi trả, chưa lọc người gửi phản hồi.
- Khi thắng Server xóa peer. Nếu muốn retry cả phản hồi thắng thì phải giữ kết quả cuối và mã phiên/request; bản ngắn này không làm điều đó.
- Nếu Client tắt giữa chừng, UDP không báo EOF cho Server: trạng thái còn trong RAM. Đề yêu cầu quản lý phiên lâu dài thì thêm hết hạn/QUIT riêng và giới hạn phiên. Không tự thêm các phần ấy vào code cần thuộc.

## Câu trả lời mô tả có thể viết trong bài thi

“Thay Socket/ServerSocket và stream bằng DatagramSocket/DatagramPacket. Client mã hóa chuỗi UTF-8 để gửi; Server nhận đúng getLength, trả về IP/cổng nguồn. Vì không có kết nối giữ handler riêng, Server lưu chuỗi x theo IP+cổng từng Client; tạo một lần, giữ qua các lượt, xóa khi kết thúc. UDP không bảo đảm đủ/thứ tự/trùng, nên cần timeout và nếu gửi lại thì thêm mã phiên/request để tránh phản hồi nhầm. Client giữ nguyên socket trong ván.”

## Chạy nếu muốn

```powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi_udp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi_udp -Main Client
```

Muốn đọc/chạy bản gợi ý, chọn ClientGoiY.java hoặc `-Main ClientGoiY`. Chưa biên dịch/chạy. Không cần chạy để đọc source.
