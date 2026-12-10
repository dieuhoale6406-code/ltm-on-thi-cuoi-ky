// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.time.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("TCP 5000: chờ client");
            while (true) {
                try (Socket s = server.accept()) {
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeUTF(LocalDateTime.now().toString());
                    dos.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
