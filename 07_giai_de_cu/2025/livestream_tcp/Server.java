// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.List;

public class Server {
    static final List<String> blackList = List.of("192.168.10.100", "192.168.10.105");
    static volatile byte[] anhMoi;
    public static void main(String[] args) throws Exception {
        new ChupManHinh().start(); // Một luồng chụp chung, không chụp theo từng client.
        try (ServerSocket server = new ServerSocket(5555)) {
            while (true) {
                Socket s = server.accept();
                if (blackList.contains(s.getInetAddress().getHostAddress())) {
                    s.close(); continue;
                }
                new XuLy(s).start();
            }
        }
    }
}
class ChupManHinh extends Thread {
    public void run() {
        try {
            Robot robot = new Robot();
            Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            while (true) {
                BufferedImage image = robot.createScreenCapture(area);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", bytes);
                Server.anhMoi = bytes.toByteArray();
                Thread.sleep(100);
            }
        } catch (Exception e) { System.out.println("Khong chup duoc man hinh: " + e); }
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
            String str = dis.readUTF();
            System.out.println("Nhan: " + str);
            if (!str.equals("Please livestream")) {
                dos.writeUTF("DENY");
                dos.flush(); return;
            }
            System.out.println("Gui: OK");
            dos.writeUTF("OK");
            dos.flush();
            while (true) {
                str = dis.readUTF();
                System.out.println("Nhan: " + str);
                if (!str.equals("Get Video")) break;
                byte[] anh = Server.anhMoi; // Giữ một tham chiếu cho cả length và payload.
                if (anh == null) anh = new byte[0];
                System.out.println("Gui anh: " + anh.length + " byte");
                dos.writeInt(anh.length);
                dos.write(anh);
                dos.flush();
            }
        } catch (IOException e) { System.out.println("Da dong client: " + e); }
    }
}
