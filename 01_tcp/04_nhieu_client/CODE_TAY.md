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
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                System.out.println("Client ket noi: " + s.getRemoteSocketAddress());
                new Handler(s).start(); // start(), không gọi run() trực tiếp.
            }
        }
    }
}
class Handler extends Thread {
    final Socket s;
    Handler(Socket s) { this.s = s; }
    public void run() {
        try (s) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            while (true) {
                String request = dis.readUTF();
                if (request.equals("QUIT")) break;
                dos.writeUTF(request.toUpperCase());
                dos.flush();
            }
        } catch (IOException e) { System.out.println("Client rời đi: " + e.getMessage()); }
        finally { System.out.println("Ket thuc handler: " + s.getRemoteSocketAddress()); }
    }
}
```

## Client.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                String text = keyboard.nextLine();
                dos.writeUTF(text);
                dos.flush();
                if (text.equals("QUIT")) break;
                System.out.println(dis.readUTF());
            }
        }
    }
}
```
