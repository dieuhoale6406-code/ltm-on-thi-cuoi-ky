// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        long delay = args.length == 0 ? 0 : Long.parseLong(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Thread() {
                    public void run() {
                        try (s) {
                            s.setSoTimeout(10000);
                            DataInputStream dis = new DataInputStream(s.getInputStream());
                            String cmd = dis.readUTF(); // Giữ vì cần nhận trước khi sleep.
                            Thread.sleep(delay);
                            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                            dos.writeUTF(cmd.equals("HELLO") ? "OK" : "DENY");
                            dos.flush();
                        } catch (Exception e) { System.out.println("Đã dọn kết nối: " + e); }
                    }
                }.start();
            }
        }
    }
}
