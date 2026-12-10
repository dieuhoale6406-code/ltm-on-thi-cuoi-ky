# Code viết tay — cùng một bản với source

Đây là ví dụ biên soạn của tôi. Đọc README của bài để biết nguồn, trọng tâm và giả định. Không có bản code khác để học thêm.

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
import java.util.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.setSoTimeout(2000);
            while (true) {
                String str = sc.nextLine();
                if (str.equals("QUIT")) break;
                byte[] data = str.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                System.out.println(new String(p.getData(), 0, p.getLength(), "UTF-8"));
            }
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
```
