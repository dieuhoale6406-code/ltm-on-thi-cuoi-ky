# Các khung cần thuộc — xử lý trực tiếp

Đây là bản code ngay trong main. Không có hàm solve hoặc lớp xử lý chuỗi riêng.

## 1. TCP Server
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

## 2. TCP Client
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

## 3. UDP Server
```java
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p); // 1. Nhận gói.

                String str = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String ketQua = str.toUpperCase(); // 2. Xử lý ngay trong main.
                byte[] data = ketQua.getBytes("UTF-8");

                DatagramPacket reply = new DatagramPacket(data, data.length,
                        p.getAddress(), p.getPort());
                socket.send(reply); // 3. Trả về đúng máy/cổng vừa gửi.
            }
        }
    }
}
```

## 4. UDP Client
```java
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            String str = args.length == 0 ? "Xin chào" : args[0];
            byte[] data = str.getBytes("UTF-8");
            DatagramPacket p = new DatagramPacket(data, data.length,
                    InetAddress.getByName("localhost"), 5555);
            socket.send(p);

            DatagramPacket reply = new DatagramPacket(new byte[2048], 2048);
            socket.receive(reply);
            String ketQua = new String(reply.getData(), 0, reply.getLength(), "UTF-8");
            System.out.println(ketQua);
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
```

## 5. Thêm nhiều client / truyền byte
Nhiều client: main dùng `new Handler(server.accept()).start();`; Handler extends Thread, đọc/xử lý/ghi ngay trong run. Bản đủ ở [TCP04](../01_tcp/04_nhieu_client/CODE_TAY.md).

Ảnh TCP: phía gửi `out.writeInt(data.length); out.write(data); out.flush();`. Phía nhận kiểm tra len rồi `byte[] data = new byte[len]; in.readFully(data);`. File lớn dùng long remaining và buffer, xem [TCP05](../01_tcp/05_truyen_file/CODE_TAY.md).

## 6. Câu hệ thống MVC
Controller gọi bo.submit, trả jobId sớm. BO mở `Thread t = new Thread() { public void run() { /* TCP gửi/nhận ở đây */ } }; t.start();`. Kết quả gắn với jobId; worker lỗi thì FAILED. Không join/get ngay trong request.

[Code giấy MVC đầy đủ](../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md). MVC giữ các lớp theo mô hình, không dồn vào main rồi mất phân vai.
