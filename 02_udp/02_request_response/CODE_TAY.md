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
                socket.receive(p);
                byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
                        .toUpperCase().getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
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
            byte[] data = (args.length == 0 ? "Xin chào" : args[0]).getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
            DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
            socket.receive(p);
            System.out.println(new String(p.getData(), 0, p.getLength(), "UTF-8"));
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
```
