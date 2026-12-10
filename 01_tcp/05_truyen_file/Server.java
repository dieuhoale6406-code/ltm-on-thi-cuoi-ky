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
