# Truyền file TCP — gửi độ dài rồi write/readFully

**Học [CODE_TAY.md](CODE_TAY.md) trước:** chứa nguyên hai file đúng source hiện tại. [Server.java](Server.java) · [Client.java](Client.java).

**Nguồn:** chủ đề truyền file có trong buổi4; code này do tôi biên soạn và đổi sang write/readFully theo yêu cầu của bạn. Không coi framing int là nguyên văn thầy. [Bảng nguồn](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng

~~~text
Server: accept → đọc file vào byte[] → writeInt(length) → write(data) → flush
Client: kết nối → readInt → new byte[length] → readFully(data) → Files.write
~~~

Hai đầu đều dùng stream dữ liệu: dos ghi ra socket, dis đọc từ socket. Files.readAllBytes/Files.write làm phần file. Không cần BufferedInputStream/BufferedOutputStream hay vòng đọc từng byte trong bản này.

writeInt gửi4byte độ dài, không gửi ký tự biểu diễn số. readFully nhận đúng số byte của mảng, có thể phải đọc TCP nhiều lần bên trong. Bên gửi đóng sớm thì báo EOFException, không ghi file đích như thể đã nhận đủ.

## Vì sao không cần EOF?

Đã biết N nên đọc đủ N là xong file. Server vẫn đóng socket sau mỗi file ở ví dụ này và tiếp tục accept; về giao thức có thể mở rộng nhiều file nếu cả hai phía thêm vòng lặp. write(-1) ghi byte255, không tạo EOF; flush cũng không phải dấu kết thúc file.

## Giới hạn và bản buffer

Bản học nhanh dành cho file nhỏ, nguồn Server tin cậy gửi length hợp lệ. Đọc toàn file vào RAM; không thích hợp cho file lớn hoặc cấp phát theo length bất kỳ từ bên ngoài.

[ban_do_dai](ban_do_dai/README.md) vẫn là bản tham khảo truyền từng khối4096byte, dùng long độ dài. Không ghép Client/Server hai bản: **bản chính int4byte, bản buffer long8byte**, tiếp theo mới là nội dung.

## Hướng dẫn chạy nếu bạn tự muốn thử

Mặc định Server đọc D:/DUT/KY1NAM3/LTM/LTM_all.pdf, Client ghi received-file.bin ở thư mục chạy. Có thể sửa đường dẫn hoặc truyền args như trước; không chọn file đích trùng nguồn.

~~~powershell
./tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Server
# Terminal khác:
./tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Client
~~~

Nếu tự biên dịch trong thư mục bài: javac -encoding UTF-8 Server.java Client.java; rồi java Server và java Client ở hai terminal.

Tôi không chạy/biên dịch các lệnh trên. [Bài tự luyện](LUYEN_TAP.md).
