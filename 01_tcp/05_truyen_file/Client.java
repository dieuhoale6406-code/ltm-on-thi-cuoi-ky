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
