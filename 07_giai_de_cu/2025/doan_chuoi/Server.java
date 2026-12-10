// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.Random;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new XuLy(s).start();
            }
        }
    }
}
class XuLy extends Thread {
    final Socket s;
    XuLy(Socket s) { this.s = s; }
    public void run() {
        try (s) {
            s.setSoTimeout(10000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            String secret = "";
            String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
            Random random = new Random();
            for (int i = 0; i < 30; i++) secret += alphabet.charAt(random.nextInt(52));
            while (true) {
                String guess = dis.readUTF();
                String reply;
                if (!guess.matches("[a-zA-Z]+")) reply = "Khong dung dinh dang";
                else {
                    int c = guess.compareTo(secret);
                    reply = c == 0 ? "Chuc mung vi da doan dung" : c > 0 ? ">" : "<";
                }
                dos.writeUTF(reply);
                dos.flush();
                if (reply.equals("Chuc mung vi da doan dung")) return;
            }
        } catch (Exception e) { System.out.println("Dong client: " + e); }
    }
}
