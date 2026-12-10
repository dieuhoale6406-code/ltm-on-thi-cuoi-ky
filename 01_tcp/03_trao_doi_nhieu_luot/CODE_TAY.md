# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java

```java
import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(10000);
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    while (true) {
                        String request = dis.readUTF();
                        if (request.equals("QUIT")) break;
                        dos.writeUTF(request.toUpperCase());
                        dos.flush();
                    }
                } catch (IOException e) { System.out.println("Kết thúc phiên: " + e); }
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
import java.util.*;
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
                if (text.equals("QUIT")) break; // QUIT không có phản hồi.
                System.out.println(dis.readUTF());
            }
        }
    }
}
```
