# Caro và chia sẻ màn hình: phần ngắn cần học

**Source đầy đủ đã có trong thư mục04.** Bản caro trước dùng console để tách mạng khỏi GUI; nay có thêm ClientGUI.java với bàn15×15 để dễ hình dung. Code dưới là phần cốt lõi theo module, không phải các file độc lập.

## 1. Caro: học ba việc

- Server main accept, tạo một handler cho mỗi client; dis/dos thuộc từng kết nối.
- Server kiểm tra vai/lượt/ô trống và cập nhật dưới cùng một khóa, sau đó broadcast.
- Client click gửi tọa độ; thread nhận cập nhật bàn, không tự quyết thắng/đúng lượt.

Đoạn click dùng giao thức UTF của repo:
```java
dos.writeUTF("MOVE " + x + " " + y);
dos.flush();
```

Phần đầu xử lý nước đi ở server nằm trong CaroRoom.move synchronized, với role/turn/board lấy từ trạng thái server:
```java
if (role == 0 || role != turn) return;
if (x < 0 || x >= 15 || y < 0 || y >= 15) return;
if (board[y][x] != 0) return;
board[y][x] = role;
turn = 3 - turn;
```

Trong bản đầy đủ còn kiểm tra đã có đủ người, ván kết thúc, thắng và thông báo lỗi. Snapshot gửi trước giúp người xem vào muộn có bàn hiện tại. Không đóng socket người xem chỉ vì họ không được gửi nước đi.

Mở [Server.java](01_caro_hai_nguoi_va_nguoi_xem/Server.java), [CaroRoom.java](01_caro_hai_nguoi_va_nguoi_xem/CaroRoom.java), [ClientGUI.java](01_caro_hai_nguoi_va_nguoi_xem/ClientGUI.java). Muốn console thì dùng Client.java; không cần học GUI khi đề đã cho hàm veQuan/hienThi.

## 2. Chia sẻ màn hình TCP: nhớ length + byte

Trong thread chụp chung, đã có Robot robot và Rectangle area:
```java
BufferedImage image = robot.createScreenCapture(area);
ByteArrayOutputStream bytes = new ByteArrayOutputStream();
ImageIO.write(image, "jpg", bytes);
Server.anhMoi = bytes.toByteArray();
```

Handler nhận Get Video và gửi một snapshot đã có, không chụp lại cho từng client:
```java
byte[] anh = Server.anhMoi;
if (anh == null) anh = new byte[0];
dos.writeInt(anh.length);
dos.write(anh);
dos.flush();
```

Client đã có dis, field image và JFrame:
```java
int len = dis.readInt();
if (len < 0 || len > 10_000_000) throw new IOException();
byte[] data = new byte[len];
dis.readFully(data);
if (len > 0) {
    image = ImageIO.read(new ByteArrayInputStream(data));
    repaint();
}
```

TCP là luồng byte nên không bảo đảm một read(buffer) nhận đủ một ảnh. readFully nhận đủ len hoặc ném lỗi. Không đọc mạng trong paint; paint chỉ vẽ image đã nhận. byte[] anh phải giữ để length và payload cùng snapshot.

Mở [Server.java](03_chia_se_man_hinh_TCP/Server.java), [Client.java](03_chia_se_man_hinh_TCP/Client.java). Source có handshake, blacklist, producer chụp chung và GUI tối thiểu.

## 3. UDP chia ảnh: học sau TCP

Không gửi nguyên ảnh lớn bằng một datagram rồi mong TCP tự lo. Cần chia payload, header frameId/index/length, ghép đúng vị trí, bỏ trùng, timeout và bỏ frame thiếu. Source đầy đủ ở [UDP Server](04_chia_se_man_hinh_UDP/Server.java), [UDP Client](04_chia_se_man_hinh_UDP/Client.java).

Repo dùng header20 byte có cả count; đề luyện mới dùng16 byte và tự tính count. Hai cách đều được nếu hai đầu khớp. Không ghép server của bộ này với client của bộ kia.

## Chạy GUI caro nếu muốn
Từ gốc repo, dùng tools/run.ps1 với Example 04_ung_dung_trong_buoi_hoc/01_caro_hai_nguoi_va_nguoi_xem. Chạy Main Server trước, rồi mở2–3 terminal chạy Main ClientGUI. Cổng4567. Hai cửa sổ đầu là X/O, cửa sổ sau là người xem.

Đây là source để học; tôi chưa biên dịch/chạy GUI. Trò chơi đơn giản xét từ5 quân liên tiếp, chưa có reset ván hoặc đầy đủ luật thi đấu. Có thể học main/run và đoạn xử lý sự kiện trước, phần trang trí GUI không cần thuộc.
