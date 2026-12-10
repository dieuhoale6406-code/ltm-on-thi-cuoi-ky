# Code viết tay — cùng một bản với source

Đây là ví dụ biên soạn của tôi. Đọc README của bài để biết nguồn, trọng tâm và giả định. Không có bản code khác để học thêm.

## Server.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        // Tùy chọn minh họa: bỏ gói đầu để quan sát Client gửi lại.
        boolean dropFirst = args.length > 0 && args[0].equals("drop-first");
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                if (dropFirst) { dropFirst = false; continue; }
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
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            byte[] data = "xin chao".getBytes("UTF-8");
            for (int i = 1; i <= 3; i++) {
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
                try {
                    DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                    socket.receive(p);
                    System.out.println(new String(p.getData(), 0, p.getLength(), "UTF-8"));
                    return; // Nhận được rồi thì không gửi lại nữa.
                } catch (SocketTimeoutException e) {
                    System.out.println("Lan " + i + ": TIMEOUT");
                }
            }
            System.out.println("Khong co phan hoi sau 3 lan gui");
        }
    }
}
```
