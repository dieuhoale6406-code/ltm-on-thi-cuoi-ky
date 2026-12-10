# TCP và UDP khác nhiều hơn tên lớp

| Phần | TCP | UDP |
|---|---|---|
| Server | ServerSocket.accept trả Socket riêng từng client | DatagramSocket.receive nhận DatagramPacket |
| Client | Kết nối Socket tới host/port | Gửi packet có host/port đích; có thể connect UDP để gắn peer |
| Dữ liệu | Luồng byte; phải thống nhất UTF/int/long/length/payload | Datagram; lấy getData/getLength, tự mã hóa payload |
| Ranh giới | Một write không nhất thiết tương ứng một read | Datagram có ranh giới; buffer quá nhỏ có thể bị cắt |
| Phản hồi | Ghi vào output của Socket client đó | Gửi về địa chỉ+port nguồn của packet |
| Độ tin cậy | TCP xử lý thứ tự/truyền lại trong kết nối; kết nối vẫn có thể lỗi | Không tự đảm bảo đến đủ, đúng thứ tự hay không trùng |
| Kết thúc | Close/shutdown đầu gửi cho EOF; hoặc protocol có QUIT/độ dài | Không có EOF của một stream UDP; dùng timeout/lệnh kết thúc/trạng thái ứng dụng |
| Ảnh lớn | int length + readFully(byte[]) | Chia gói, frameId/index, ghép, bỏ trùng, deadline |

## Hai bản in hoa tương ứng

TCP trong handler/main, dis/dos đã tạo từ Socket s:
```java
dos.writeUTF(dis.readUTF().toUpperCase());
dos.flush();
```

UDP trong main, socket là DatagramSocket đã bind:
```java
DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
socket.receive(p);
byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
        .toUpperCase().getBytes("UTF-8");
socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
```

writeUTF/readUTF có framing modifiedUTF-8 của DataStream, không phải cùng wire format với getBytes("UTF-8") thuần của ví dụUDP. Khi chuyển giao thức, giữ nghiệp vụ in hoa nhưng đổi gửi/nhận, framing, peer, phiên và mất/trùng dữ liệu. Không chỉ thay ServerSocket bằng DatagramSocket rồi giữ code readUTF/writeUTF nguyên.

Thread là cách phục vụ đồng thời, không phải đặc tính chỉ TCP có. UDP cũng có thể dùng worker/thread; phải chép payload/peer trước khi tái sử dụng buffer. UDP connect không tạo bảo đảm TCP. Đọc thêm [bảng chuyển giao thức](06_chuyen_TCP_sang_UDP_va_nguoc_lai/README.md).
