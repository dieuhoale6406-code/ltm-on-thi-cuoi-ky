# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                System.out.println(new String(p.getData(), p.getOffset(), p.getLength(), "UTF-8"));
            }
        }
    }
}
```

## Client.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] data = "Xin chào".getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
        }
    }
}
```
