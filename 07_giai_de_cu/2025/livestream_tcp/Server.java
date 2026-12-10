// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
import java.net.*;
import java.io.*;
import java.awt.*;
import java.util.Arrays;
import javax.imageio.ImageIO;
public class Server {
    static String[] blackList = {"192.168.10.100", "192.168.10.105"};
    static volatile byte[] img;
    public static void main(String[] args) throws Exception {
        Robot r = new Robot();
        img = capture(r); // Có ảnh đầu tiên trước khi nhận Client.
        new Thread(() -> {
            try {
                while (true) {
                    img = capture(r);
                    Thread.sleep(100);
                }
            } catch (Exception e) { img = null; System.out.println(e); }
        }).start();
        try (ServerSocket server = new ServerSocket(5555)) {
            while (true) {
                Socket s = server.accept();
                if (Arrays.asList(blackList).contains(s.getInetAddress().getHostAddress())) {
                    s.close();
                    continue;
                }
                new Thread(() -> {
                    try (s) {
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        while (true) {
                            String req = dis.readUTF();
                            System.out.println("Client: " + req);
                            if (req.equals("Please livestream")) {
                                dos.writeUTF("OK");
                                System.out.println("Server: OK");
                            } else if (req.equals("Get Video")) {
                                byte[] data = img; // Cùng một ảnh cho length và payload.
                                if (data == null) break;
                                dos.writeInt(data.length);
                                dos.write(data);
                                System.out.println("Server: " + data.length + " bytes");
                            } else break;
                            dos.flush();
                        }
                    } catch (IOException e) { System.out.println(e); }
                }).start();
            }
        }
    }
    static byte[] capture(Robot r) throws Exception {
        Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        ImageIO.write(r.createScreenCapture(area), "jpg", b);
        return b.toByteArray();
    }
}
