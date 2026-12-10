# Chuyển TCP ↔ UDP — P1

| Nội dung | TCP | UDP |
|---|---|---|
| Server | ServerSocket + accept + Socket | DatagramSocket bind port |
| Client | Socket(host,port) | DatagramSocket, gửi packet có đích |
| Dữ liệu | Stream; phải đặt framing | DatagramPacket; đọc getLength |
| Trả lời | output của socket client | IP + port nguồn packet |
| Nhiều lượt | Kết nối giữ trạng thái | Lưu trạng thái theo peer/sessionId |
| Kết thúc | close/EOF | QUIT hoặc hết hạn ở tầng ứng dụng |
| Dữ liệu lớn | độ dài + readFully | chia gói + id + ghép + timeout |
| Độ tin cậy | TCP xử lý thứ tự/gửi lại | ứng dụng quyết định ACK/retry/bỏ |

Không chỉ thay tên lớp. Giữ đoạn xử lý trực tiếp nhưng đổi tầng truyền tải, framing, cách định danh client, kết thúc và xử lý mất/trùng gói. Nếu request làm thay đổi dữ liệu, retry cần requestId/idempotency. Chuyển ảnh UDP → TCP bỏ ghép datagram, thêm độ dài ảnh; vẫn cần frame cache và thread giao diện.

## Câu trả lời viết giấy
“Thay ServerSocket/Socket và stream bằng DatagramSocket/DatagramPacket. Server nhận payload đúng độ dài và trả về IP/port nguồn. Với phiên nhiều lượt, lưu trạng thái theo client. Với ảnh, chia nhỏ, gắn frameId/packetId và ghép đúng thứ tự, bỏ trùng, đặt timeout. UDP không tự bảo đảm nhận đủ nên chọn gửi lại hoặc bỏ frame theo mục tiêu ứng dụng.”

## Source để so sánh trực tiếp
[TCP cùng nghiệp vụ](../../01_tcp/02_gui_chuoi_nhan_ket_qua/Server.java) ↔ [UDP cùng nghiệp vụ](../02_request_response/Server.java).
