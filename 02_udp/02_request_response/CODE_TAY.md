# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p); // 1. Nhận gói.

                String str = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String ketQua = str.toUpperCase(); // 2. Xử lý ngay trong main.
                byte[] data = ketQua.getBytes("UTF-8");

                DatagramPacket reply = new DatagramPacket(data, data.length,
                        p.getAddress(), p.getPort());
                socket.send(reply); // 3. Trả về đúng máy/cổng vừa gửi.
            }
        }
    }
}
```

## Client.java
```java
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            String str = args.length == 0 ? "Xin chào" : args[0];
            byte[] data = str.getBytes("UTF-8");
            DatagramPacket p = new DatagramPacket(data, data.length,
                    InetAddress.getByName("localhost"), 5555);
            socket.send(p);

            DatagramPacket reply = new DatagramPacket(new byte[2048], 2048);
            socket.receive(reply);
            String ketQua = new String(reply.getData(), 0, reply.getLength(), "UTF-8");
            System.out.println(ketQua);
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
```
