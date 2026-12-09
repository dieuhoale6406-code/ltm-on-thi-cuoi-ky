# 6 khung phải thuộc — bản viết tay
Các khung dưới là đoạn trích; cần imports java.io.*, java.net.* và đặt vào main/method/class theo mô tả. Bản chương trình đầy đủ trong phần01/02/05.

## 1. TCP server một lượt (trong main throws Exception)
```java
try (ServerSocket server = new ServerSocket(5000)) {
    while (true) {
        try (Socket s = server.accept()) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            String result = solve(in.readUTF());
            out.writeUTF(result); out.flush();
        } catch (IOException e) { System.out.println(e); }
    }
}
```
solve là hàm nghiệp vụ phải viết theo đề. DateTime không nhận request thì bỏ read và gửi thời gian trực tiếp.

## 2. TCP client (trong main throws Exception)
```java
try (Socket s = new Socket("localhost", 5000)) {
    DataInputStream in = new DataInputStream(s.getInputStream());
    DataOutputStream out = new DataOutputStream(s.getOutputStream());
    out.writeUTF("abc"); out.flush();
    System.out.println(in.readUTF());
}
```
Nhiều lượt: thêm vòng lặp bên trong try, thống nhất QUIT có trả lời không.

## 3. Nhiều client
```java
while (true) {
    Socket s = server.accept();
    new Handler(s).start();
}
```
Handler extends Thread, giữ Socket, run chứa xử lý và try đóng socket. **Không** đóng s ở luồng accept ngay sau start.

## 4. UDP server (trong main throws Exception; thêm UTF_8 import)
```java
try (DatagramSocket socket = new DatagramSocket(5555)) {
    while (true) {
        DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
        socket.receive(p);
        String s = new String(p.getData(), 0, p.getLength(),
                            java.nio.charset.StandardCharsets.UTF_8);
        byte[] b = solve(s).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(b, b.length, p.getAddress(), p.getPort()));
    }
}
```
Client: DatagramSocket() →setSoTimeout →send packet có host/port →receive →decode đúng length. Không accept.

## 5. Byte TCP
```java
// Gửi (out là DataOutputStream)
out.writeInt(data.length); out.write(data); out.flush();
// Nhận (in là DataInputStream)
int len = in.readInt();
if (len < 0 || len > 10_000_000) throw new IOException();
byte[] data = new byte[len]; in.readFully(data);
```
Hai đoạn ở hai phía khác nhau. Truyền file lớn dùng vòng buffer và long remaining để không nạp cả file vào RAM.

## 6. Việc lâu
```java
Job job = service.submit(owner, input); // service có queue/worker từ trước
response.setStatus(202);
response.getWriter().print(job.id);
```
Đây chỉ là ý chính trong controller. Cần auth/validate/overload handling. Worker: RUNNING →solve →lưu result →DONE; catch →FAILED. GET status kiểm tra id+owner, không solve lại. Xem bản10 dòng phần05.
