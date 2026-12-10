# Truyền file TCP — write / readFully

**Bản chính đã đổi:** gửi int độ dài, sau đó byte[]; nhận readInt rồi readFully. Đây là bản ôn tôi biên soạn theo yêu cầu của bạn, không phải code nguyên văn của thầy.

Nhớ: **đọc file → writeInt(length) → write(data) → flush**; phía nhận **readInt → tạo mảng → readFully → ghi file**.

## Server.java — nguyên file
~~~java
// NGUON: Ban on tap tu bien soan; doi sang write/readFully theo yeu cau cua ban.
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    byte[] data = Files.readAllBytes(Path.of(
                        args.length == 0 ? "D:/DUT/KY1NAM3/LTM/LTM_all.pdf" : args[0]));
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeInt(data.length);
                    dos.write(data);
                    dos.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
~~~

## Client.java — nguyên file

~~~java
// NGUON: Ban on tap tu bien soan; doi sang write/readFully theo yeu cau cua ban.
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            byte[] data = new byte[dis.readInt()];
            dis.readFully(data);
            Files.write(Path.of(args.length == 0 ? "received-file.bin" : args[0]), data);
        }
    }
}
~~~

## Các dòng cần hiểu

- Files.readAllBytes(Path.of(...)): đọc file vào byte[]. Path.of tạo đường dẫn, không đọc file.
- dos.writeInt(data.length): gửi4byte int cho biết số byte nội dung.
- dos.write(data): gửi nội dung, không phải gửi tên/đường dẫn.
- new byte[dis.readInt()]: đọc độ dài rồi tạo mảng đúng kích thước.
- dis.readFully(data): đọc đủ mảng; nếu đầu gửi kết thúc sớm thì ném EOFException. read(data) một lần không bảo đảm đầy mảng.
- Files.write(...,data): tạo/ghi đè file đích sau khi đã nhận đủ; try(s) tự đóng socket.

Không cần gửi write(-1), không nhận đến EOF để xác định ranh giới. Server vẫn đóng socket sau một file trong ví dụ; readFully đã biết kết thúc nội dung nhờ độ dài, không cần chờ đóng.

**Phạm vi học nhanh:** file nhỏ, Server của bài gửi độ dài hợp lệ; toàn file nằm trong RAM ở cả hai phía. Không dùng bản này cho file lớn/độ dài bất kỳ từ nguồn không tin cậy. Khi đề bắt kiểm tra length hoặc đọc theo buffer, viết thêm đúng yêu cầu.

**Không ghép nhầm:** bản này dùng writeInt/readInt (4byte). [ban_do_dai](ban_do_dai/README.md) dùng writeLong/readLong (8byte) và buffer4096 cho file lớn; hai cặp không tương thích.

Đường dẫn mặc định và args giữ như trước; viết giấy có thể thay bằng đường dẫn cố định. [Giải thích/hướng dẫn chạy](README.md) · [Bài tự luyện](LUYEN_TAP.md).

Chỉ đọc/sửa source, không chạy hay biên dịch Java.
