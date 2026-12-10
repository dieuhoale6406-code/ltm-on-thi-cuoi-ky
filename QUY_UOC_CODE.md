# Một cách viết thống nhất, ưu tiên ngắn để viết tay

## 1. Dùng cùng tên vai trò
- `s`: Socket giao tiếp TCP; `server`: ServerSocket; `socket`: DatagramSocket.
- `dis`: DataInputStream; `dos`: DataOutputStream. Giữ hai tên này để nhìn khung bài là nhận ra chiều đọc/ghi.
- `p`: packet nhận; `data`: byte[] cần gửi. Không bắt đổi mọi biến nghiệp vụ thành một chữ.
- Khi có đủ hai stream, khai báo dis trước, dos sau. Gửi đủ một yêu cầu/phản hồi rồi flush một lần; sau đó mới chờ dữ liệu tiếp theo.

## 2. Một lần đọc, một lần dùng: gộp ngay
```java
dos.writeUTF(dis.readUTF().toUpperCase());
dos.flush();
System.out.println(dis.readUTF());
```
Đây là các ví dụ thao tác riêng ở phía tương ứng, không đặt cả ba dòng liên tiếp trên server rồi chờ client vô cớ. Không tạo String str, ketQua hoặc result chỉ để chuyển vào lệnh kế tiếp.

UDP vẫn giữ byte[] vì cần cả payload và số byte:
```java
byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
        .toUpperCase().getBytes("UTF-8");
socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
```

## 3. Kiểm tra hoặc dùng lại: phải giữ biến
```java
String request = dis.readUTF();
if (request.equals("QUIT")) break;
dos.writeUTF(request.toUpperCase());
dos.flush();
```
Không thay hai lần xuất hiện request bằng hai lệnh readUTF: như vậy là đọc hai thông điệp khác nhau.

Các biến cần giữ: độ dài ảnh để kiểm tra/cấp buffer; n byte vừa đọc để ghi/trừ remaining; dữ liệu trước sleep; tham chiếu frame dùng cho length+payload; trạng thái volatile chụp một lần để trả kết quả nhất quán. Có biến chỉ xuất hiện một lần nhưng vẫn cần giữ giá trị trước một bước có thể lỗi hoặc trước khi gửi cờ thành công.

## 4. Thread và MVC
Thread chỉ tạo rồi start thì viết `new Thread() { public void run() { /* xử lý */ } }.start();`. Thread còn setDaemon/join hoặc dùng lại mới giữ biến. Hai bài TCP2025 dùng `new Thread(() -> { /* xử lý */ }).start()` theo mẫu ngắn bạn gửi; đây là cùng vai trò Runnable, không phải helper bên ngoài. Giữ một cách viết nhất quán trong từng bài.

Trong Worker của bài MVC hiện tại: `dos.writeLong(Model.solve(dis.readLong())); dos.flush();`. Hai phía cùng dùng long → long. Chỉ giữ biến result nếu cần kiểm tra hoặc dùng nhiều lần; không còn cờ boolean tự bổ sung ở bản trước.

MVC vẫn giữ Controller/BO/Model và dữ liệu Job. Code ngắn không có nghĩa dồn hết mô hình vào main. Nhiều client vẫn xử lý trong run. Không ghép nhiều câu lệnh vào một dòng chỉ để giảm số dòng; ưu tiên cùng khung và ít biến thừa.

## 5. Bài luyện
Bản code giấy lấy cùng source với bài chạy. Trang đục lỗ và trắc nghiệm dùng cùng dis/dos và kiểu gộp này. Các bài mới ghi rõ giả định, không đánh đồng đoạn trích với chương trình Java độc lập.


## Socket đã có: dùng try(s), không tạo alias
```java
Socket s = server.accept();
new Thread() {
    public void run() {
        try (s) {
            // dis/dos và xử lý ở đây.
        } catch (IOException e) { System.out.println(e); }
    }
}.start();
```
Biến s ở đây là local không gán lại (effectively final). Nếu handler giữ s làm field thì khai báo final Socket s và gán trong constructor. Java9+ cho phép try(s). Khi chưa có biến s, try(Socket s = new Socket(...)) vẫn là cách khai báo/tự đóng ngắn; điều cần tránh là Socket socket rồi lại Socket s = socket chỉ để đặt tên lần hai.
