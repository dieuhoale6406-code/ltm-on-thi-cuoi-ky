// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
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
