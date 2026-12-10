# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        while (true) {
            try (Socket s = server.accept()) {
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());

                String str = in.readUTF();       // 1. Nhận chuỗi.
                String ketQua = str.toUpperCase(); // 2. Xử lý ngay tại đây.
                out.writeUTF(ketQua);            // 3. Gửi kết quả.
                out.flush();
            } catch (IOException e) {
                System.out.println(e.getMessage());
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
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF(args.length == 0 ? "xin chao" : args[0]);
            out.flush();
            System.out.println(in.readUTF());
        }
    }
}
```
