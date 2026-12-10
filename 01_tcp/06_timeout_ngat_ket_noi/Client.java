// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5000), 3000); // Timeout kết nối.
            s.setSoTimeout(1000); // Demo 1s; đề yêu cầu 10s thì đổi 10000.
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeUTF("HELLO");
            dos.flush();
            System.out.println(dis.readUTF());
        } catch (SocketTimeoutException e) { System.out.println("TIMEOUT"); }
          catch (EOFException e) { System.out.println("Server đã đóng kết nối"); }
          catch (IOException e) { System.out.println("Lỗi kết nối: " + e.getMessage()); }
    }
}
