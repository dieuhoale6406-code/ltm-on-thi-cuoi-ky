# Bản code giấy: truyền file đến EOF

Học hai phía cùng một vòng đọc/ghi byte. Không write(-1), không gửi độ dài trong bản này. try(...) tự đóng file/socket và flush BufferedOutputStream. args chỉ để đổi đường dẫn; khi viết giấy có thể dùng chuỗi đường dẫn cố định.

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
                try (Socket s = server.accept();
                     BufferedInputStream bis = new BufferedInputStream(new FileInputStream(
                             args.length == 0 ? "D:/DUT/KY1NAM3/LTM/LTM_all.pdf" : args[0]));
                     BufferedOutputStream bos = new BufferedOutputStream(s.getOutputStream())) {
                    int c;
                    while ((c = bis.read()) != -1) bos.write(c);
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
                // Ket thuc try: dong bos (tu flush), bis va socket cua client nay.
                // Client thay EOF; ServerSocket van cho client tiep theo.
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
        try (Socket s = new Socket("localhost", 5000);
             BufferedInputStream bis = new BufferedInputStream(s.getInputStream());
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(
                     args.length == 0 ? "received-file.bin" : args[0]))) {
            int c;
            while ((c = bis.read()) != -1) bos.write(c);
        }
    }
}
```

[Giải thích EOF và write(-1)](README.md) · [Bản độ dài nâng cao](ban_do_dai/README.md)
