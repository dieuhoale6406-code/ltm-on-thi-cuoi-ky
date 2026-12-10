# Chat TCP hai chiều — gửi và nhận độc lập

Mỗi bên có hai luồng: main chờ bàn phím rồi gửi bằng dos; thread phụ chờ tin bằng dis và in ra. Vì vậy server có thể gửi hai tin liên tiếp, client cũng có thể chủ động gửi mà không cần chờ đúng lượt. Một kết nối TCP dùng cho cả hai chiều.

Đây là demo một server và một client, không phải chat nhóm/nhiều client. Viết trực tiếp trong main/run, không tách hàm phụ. Giữ str vì cùng một giá trị phải được kiểm tra QUIT và gửi/in; không thay bằng hai lần nextLine/readUTF.

Không đặt setSoTimeout(10000): chat tương tác có thể chờ người kia nhiều hơn10 giây. Dùng QUIT hoặc đóng kết nối để kết thúc. Nếu muốn phát hiện người dùng im lặng/mất mạng trong hệ thống thật, phải thiết kế timeout/heartbeat riêng.

Source: [Server.java](Server.java), [Client.java](Client.java). Chưa biên dịch/chạy theo yêu cầu chỉ học source.

## Chạy nếu muốn

Mở terminal tại thư mục này:

```powershell
javac -encoding UTF-8 Server.java Client.java
java Server
```

Terminal thứ hai, cùng thư mục:

```powershell
java Client
```

Nhập chữ rồi Enter ở mỗi terminal. QUIT là lệnh riêng, không phải tin nhắn thông thường. Client ở máy khác cần thay localhost bằng IP server và kết nối được tới cổng5000.

## Vì sao có System.exit(0)?

Khi nhận QUIT/EOF, thread nhận đóng socket và kết thúc **tiến trình Java demo của chính bên đó**, kể cả main đang bị chặn trong nhập bàn phím. Nhờ vậy không cần bấm Enter thêm để thoát. Cách này chỉ dành cho chương trình console độc lập; không đem System.exit vào servlet/BO hoặc server đang phục vụ nhiều người. Các chương trình đó cần cơ chế dừng phiên riêng.

## Ghi nhớ khi code giấy

- Khởi tạo: Socket → dis/dos → một thread nhận → main gửi.
- Chỉ một thread đọc dis và một thread ghi dos trên mỗi phía.
- Gửi: keyboard.nextLine → writeUTF → flush → kiểm tra QUIT.
- Nhận: readUTF → kiểm tra QUIT → println.
- Việc hai thread đều có thể chờ không khóa việc nhắn tin: thread nhận chờ mạng, main vẫn có thể nhận bàn phím và gửi.
