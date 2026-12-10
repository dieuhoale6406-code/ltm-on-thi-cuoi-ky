// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            System.out.println(dis.readUTF());
        }
    }
}
