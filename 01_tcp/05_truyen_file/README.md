# Truyền một file rồi đóng kết nối — bản chính, dễ viết tay

> **Nguồn và phạm vi:** Bản viết lại gần vòng lặp truyền file buổi 4 và ví dụ bạn gửi. Học bản EOF; đường dẫn/args và try tự đóng do bản ôn chọn. Không gửi byte -1. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Học bản này trước.** Gửi từng byte qua BufferedInputStream/BufferedOutputStream, client đọc đến EOF. Không cần Path, Files, writeLong hay biến remaining khi chỉ gửi một file rồi đóng kết nối.

## Luồng
Server accept → mở file → đọc byte và gửi → đóng đầu gửi/socket. Client kết nối → nhận byte ghi file → khi stream kết thúc, read trả-1 → đóng file. ServerSocket vẫn sống trong while, chỉ socket phục vụ client đó đóng.

```java
int c;
while ((c = bis.read()) != -1) bos.write(c);
```

Hai bên dùng cùng vòng lặp trên: server đọc từ file/ghi ra socket; client đọc từ socket/ghi ra file. c phải giữ vì dùng cả kiểm tra EOF và ghi byte. Không gọi read lần nữa trong write, vì sẽ bỏ mất byte.

## Không dùng bos.write(-1)
read() trả int0..255 cho byte, còn-1 báo stream đã hết. write(int) chỉ ghi8 bit thấp: write(-1) ghi thêm byte255 (0xFF), không tạo EOF. Tệp nhận sẽ thừa byte; PDF có thể vẫn mở được nhưng không còn giống hệt nguồn.

EOF đến khi server đóng đầu gửi/socket, không phải một byte đánh dấu trong dữ liệu. Nếu chỉ flush mà giữ kết nối mở, client vẫn chờ ở read tiếp theo. Ở đây thoát try-with-resources sẽ đóng bos; BufferedOutputStream.close tự flush nên không cần thêm flush cuối file rồi close ngay.

## Source và chạy nếu muốn
[Server.java](Server.java), [Client.java](Client.java). Mặc định server đọc D:/DUT/KY1NAM3/LTM/LTM_all.pdf, client ghi received-file.bin ở thư mục chạy lệnh. Có thể sửa đường dẫn hoặc truyền args. Không chọn đường dẫn đích trùng file nguồn.

```powershell
./tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Server
# Terminal khác:
./tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Client
```

Nếu biên dịch trực tiếp trong thư mục bài: javac -encoding UTF-8 Server.java Client.java; chạy java Server, rồi java Client ở terminal khác. Đây là hướng dẫn, chưa được tôi chạy xác nhận.

## Vì sao bản cũ gửi độ dài?
Đó là cách định khung tổng quát hơn: biết phải nhận bao nhiêu byte, báo lỗi khi EOF sớm, có thể thiết kế nhiều file/thông điệp trên cùng kết nối. Bản cũ đã chuyển sang [ban_do_dai](ban_do_dai/README.md), không bắt buộc học trước.

| EOF — học trước | Có độ dài — đọc bổ sung |
|---|---|
| Một file rồi đóng đầu gửi | Có N để xác định ranh giới file |
| Code ngắn, không cần số byte trước | Kiểm tra nhận đủ N, dễ mở rộng giữ kết nối |
| Không chỉ dựa vào EOF mà biết được mọi trường hợp file bị thiếu | EOF trước N có thể báo thiếu dữ liệu |

Mỗi cặp Server/Client phải dùng cùng giao thức. Không dùng client EOF với server độ dài: header8 byte sẽ bị ghi vào file; chiều ngược lại cũng không đúng.
