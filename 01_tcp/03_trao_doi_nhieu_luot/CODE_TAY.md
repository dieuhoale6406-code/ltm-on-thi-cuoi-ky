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
                    DataInputStream in = new DataInputStream(s.getInputStream());
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    while (true) {
                        String request = in.readUTF();
                        if (request.equals("QUIT")) break;
                        String ketQua = request.toUpperCase();
                        out.writeUTF(ketQua);
                        out.flush();
                    }
                } catch (IOException e) { System.out.println("Kết thúc phiên: " + e); }
            }
        }
    }
}
```

## Client.java
```java
import java.io.*;
import java.net.*;
import java.util.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                String text = keyboard.nextLine();
                out.writeUTF(text); out.flush();
                if (text.equals("QUIT")) break; // QUIT không có phản hồi.
                System.out.println(in.readUTF());
            }
        }
    }
}
```
