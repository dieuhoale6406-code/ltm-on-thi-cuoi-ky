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
