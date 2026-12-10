# Các khung cần thuộc — xử lý trực tiếp

Đây là bản code ngay trong main. Không có hàm solve hoặc lớp xử lý chuỗi riêng.

## 1. TCP Server
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeUTF(dis.readUTF().toUpperCase());
                    dos.flush();
                } catch (IOException e) { System.out.println(e); }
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
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeUTF(args.length == 0 ? "xin chao" : args[0]);
            dos.flush();
            System.out.println(dis.readUTF());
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
                socket.receive(p);
                byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
                        .toUpperCase().getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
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
            byte[] data = (args.length == 0 ? "Xin chào" : args[0]).getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
            DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
            socket.receive(p);
            System.out.println(new String(p.getData(), 0, p.getLength(), "UTF-8"));
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
```

## 5. Thêm nhiều client / truyền byte
Nhiều client: main dùng `new Handler(server.accept()).start();`; Handler extends Thread, đọc/xử lý/ghi ngay trong run. Bản đủ ở [TCP04](../01_tcp/04_nhieu_client/CODE_TAY.md).

Ảnh TCP: phía gửi `dos.writeInt(data.length); dos.write(data); dos.flush();`. Phía nhận kiểm tra len rồi `byte[] data = new byte[len]; dis.readFully(data);`. File một lần rồi đóng: dùng int c; while((c=bis.read())!=-1) bos.write(c); như [TCP05 đơn giản](../01_tcp/05_truyen_file/CODE_TAY.md). Khi cần nhận đúng N byte/giữ kết nối, xem [bản độ dài bổ sung](../01_tcp/05_truyen_file/ban_do_dai/README.md).

## 6. Câu hệ thống MVC
Controller gọi bo.submit, trả jobId sớm. BO mở `new Thread() { public void run() { /* TCP gửi/nhận ở đây */ } }.start();`. Kết quả gắn với jobId; worker lỗi thì FAILED. Không join/get ngay trong request.

[Code giấy MVC đầy đủ](../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md). MVC giữ các lớp theo mô hình, không dồn vào main rồi mất phân vai.
