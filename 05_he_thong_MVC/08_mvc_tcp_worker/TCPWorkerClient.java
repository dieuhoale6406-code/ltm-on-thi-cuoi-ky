// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;

// Chỉ đọc nếu muốn tách riêng đoạn TCP để học; BO không gọi chương trình này.
public class TCPWorkerClient {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 6001)) {
            s.setSoTimeout(240000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeLong(12);
            dos.flush();
            System.out.println(dis.readLong());
        }
    }
}
