# Code viết tay — cùng một bản với source

Đây là ví dụ biên soạn của tôi. Server.java là bản một Thread; ServerNhieuThread.java là bản mỗi gói một Thread. Cả hai dùng chung Client.java. Code dưới đồng bộ với các file source; chọn một Server để học đối chiếu.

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

## ServerNhieuThread.java
```java
// NGUON: Vi du on tap do toi bo sung theo yeu cau cua ban, khong phai code nguyen van cua thay.
import java.net.*;
public class ServerNhieuThread {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                new Thread() {
                    public void run() {
                        try {
                            Thread.sleep(1000); // Gia lap xu ly lau; chi in hoa thi bo dong nay.
                            byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
                                    .toUpperCase().getBytes("UTF-8");
                            socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                        } catch (Exception e) {
                            System.out.println(e);
                        }
                    }
                }.start();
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
