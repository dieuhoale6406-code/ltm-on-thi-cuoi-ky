# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.io.*;
import java.net.*;
import java.nio.file.*;
public class Server {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) { System.out.println("Server <đường-dẫn-file>"); return; }
        Path file = Path.of(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept(); InputStream fileIn = Files.newInputStream(file)) {
                    DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
                    long remaining = Files.size(file);
                    dos.writeLong(remaining); // Giao thức: long độ dài + đúng số byte.
                    byte[] buffer = new byte[4096];
                    while (remaining > 0) {
                        int n = fileIn.read(buffer, 0, (int)Math.min(buffer.length, remaining));
                        if (n < 0) throw new EOFException("File bị thay đổi khi truyền");
                        dos.write(buffer, 0, n); remaining -= n;
                    }
                    dos.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
```

## Client.java
```java
import java.io.*;
import java.net.*;
import java.nio.file.*;
public class Client {
    public static void main(String[] args) throws Exception {
        Path target = Path.of(args.length == 0 ? "received-file.bin" : args[0]);
        try (Socket s = new Socket("localhost", 5000);
             OutputStream fileOut = Files.newOutputStream(target)) {
            DataInputStream dis = new DataInputStream(new BufferedInputStream(s.getInputStream()));
            long left = dis.readLong();
            if (left < 0) throw new IOException("Độ dài không hợp lệ");
            byte[] buffer = new byte[4096];
            while (left > 0) {
                int n = dis.read(buffer, 0, (int)Math.min(left, buffer.length));
                if (n == -1) throw new EOFException("Thiếu dữ liệu");
                fileOut.write(buffer, 0, n); left -= n;
            }
            System.out.println("Đã nhận đủ file");
        }
    }
}
```
