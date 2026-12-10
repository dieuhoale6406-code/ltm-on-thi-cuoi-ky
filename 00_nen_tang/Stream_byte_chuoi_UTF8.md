# Byte, chuỗi và stream — P1
TCP cặp chuẩn trong tài liệu: `DataOutputStream.writeUTF` ↔ `DataInputStream.readUTF`, `writeInt` ↔ `readInt`, `writeLong` ↔ `readLong`. Hai đầu phải thống nhất kiểu và thứ tự. `writeUTF` dùng modified UTF-8 kèm độ dài, không tương thích trực tiếp với text line hoặc HTTP; giới hạn nội dung mã hóa 65535 byte.

UDP: `byte[] data = text.getBytes(StandardCharsets.UTF_8);` rồi dùng `data.length`, không dùng `text.length()`. Nhận: `new String(p.getData(), p.getOffset(), p.getLength(), UTF_8)`. Buffer có thể dài hơn dữ liệu thực nhận; không decode cả buffer rồi cắt theo số ký tự.

TCP nhị phân: gửi `writeInt(bytes.length); write(bytes); flush();`. Nhận `int len=dis.readInt();` kiểm tra giới hạn, cấp buffer rồi `dis.readFully(bytes)`. `read(buffer)` có thể đọc ít hơn kích thước buffer; `-1` nghĩa EOF. Không gửi `-1` bằng `write(-1)` làm dấu kết thúc file: đó là byte 255.

Buffered output phải flush trước khi chờ đầu kia trả lời. Truyền file đến EOF chỉ phù hợp khi bên gửi đóng hoặc shutdown chiều gửi; truyền độ dài cho phép giữ kết nối cho thông điệp tiếp theo.

Tự kiểm: chuỗi tiếng Việt có cùng `length()` và số byte UTF-8 không? Không nhất thiết.
