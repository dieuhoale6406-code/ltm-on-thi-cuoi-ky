# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        long delay = args.length == 0 ? 0 : Long.parseLong(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> {
                    try (Socket s = socket) {
                        s.setSoTimeout(10000);
                        String cmd = new DataInputStream(s.getInputStream()).readUTF();
                        Thread.sleep(delay);
                        DataOutputStream out = new DataOutputStream(s.getOutputStream());
                        out.writeUTF(cmd.equals("HELLO") ? "OK" : "DENY"); out.flush();
                    } catch (Exception e) { System.out.println("Đã dọn kết nối: " + e); }
                }).start();
            }
        }
    }
}
```

## Client.java
```java
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5000), 3000); // Timeout kết nối.
            s.setSoTimeout(1000); // Demo 1s; đề yêu cầu 10s thì đổi 10000.
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF("HELLO"); out.flush();
            System.out.println(new DataInputStream(s.getInputStream()).readUTF());
        } catch (SocketTimeoutException e) { System.out.println("TIMEOUT"); }
          catch (EOFException e) { System.out.println("Server đã đóng kết nối"); }
          catch (IOException e) { System.out.println("Lỗi kết nối: " + e.getMessage()); }
    }
}
```
