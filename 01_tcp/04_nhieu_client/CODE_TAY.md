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
                Socket s = server.accept();
                new Handler(s).start(); // start(), không gọi run() trực tiếp.
            }
        }
    }
}
class Handler extends Thread {
    final Socket s;
    Handler(Socket s) { this.s = s; }
    public void run() {
        try (Socket closeWhenDone = s) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            String str = in.readUTF();
            String ketQua = str.toUpperCase();
            out.writeUTF(ketQua);
            out.flush();
        } catch (IOException e) { System.out.println("Client rời đi: " + e.getMessage()); }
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
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF(args.length == 0 ? "nhieu client" : args[0]); out.flush();
            System.out.println(new DataInputStream(s.getInputStream()).readUTF());
        }
    }
}
```
