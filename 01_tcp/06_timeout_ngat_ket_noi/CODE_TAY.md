# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        long delay = args.length == 0 ? 0 : Long.parseLong(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Thread() {
                    public void run() {
                        try (s) {
                            s.setSoTimeout(10000);
                            DataInputStream dis = new DataInputStream(s.getInputStream());
                            String cmd = dis.readUTF(); // Giữ vì cần nhận trước khi sleep.
                            Thread.sleep(delay);
                            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                            dos.writeUTF(cmd.equals("HELLO") ? "OK" : "DENY");
                            dos.flush();
                        } catch (Exception e) { System.out.println("Đã dọn kết nối: " + e); }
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
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5000), 3000); // Timeout kết nối.
            s.setSoTimeout(1000); // Demo 1s; đề yêu cầu 10s thì đổi 10000.
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeUTF("HELLO");
            dos.flush();
            System.out.println(dis.readUTF());
        } catch (SocketTimeoutException e) { System.out.println("TIMEOUT"); }
          catch (EOFException e) { System.out.println("Server đã đóng kết nối"); }
          catch (IOException e) { System.out.println("Lỗi kết nối: " + e.getMessage()); }
    }
}
```
