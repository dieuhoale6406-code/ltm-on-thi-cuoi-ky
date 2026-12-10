import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Server {
    static volatile byte[] anhMoi;
    public static void main(String[] args) throws Exception {
        new ChupManHinh().start(); // Một luồng chụp chung, không chụp theo từng client.
        try (ServerSocket server = new ServerSocket(5555)) {
            while (true) {
                Socket s = server.accept();
                String ip = s.getInetAddress().getHostAddress();
                if (ip.equals("192.168.10.100") || ip.equals("192.168.10.105")) {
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
    Socket socket;
    XuLy(Socket socket) { this.socket = socket; }
    public void run() {
        try (Socket s = socket) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            if (!in.readUTF().equals("Please livestream")) {
                out.writeUTF("DENY"); out.flush(); return;
            }
            out.writeUTF("OK"); out.flush();
            while (true) {
                if (!in.readUTF().equals("Get Video")) break;
                byte[] anh = Server.anhMoi; // Giữ một tham chiếu cho cả length và payload.
                if (anh == null) anh = new byte[0];
                out.writeInt(anh.length);
                out.write(anh);
                out.flush();
            }
        } catch (IOException e) { System.out.println("Da dong client: " + e); }
    }
}
