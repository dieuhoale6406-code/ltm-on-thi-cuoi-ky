// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                String text = keyboard.nextLine();
                dos.writeUTF(text);
                dos.flush();
                if (text.equals("QUIT")) break; // QUIT không có phản hồi.
                System.out.println(dis.readUTF());
            }
        }
    }
}
