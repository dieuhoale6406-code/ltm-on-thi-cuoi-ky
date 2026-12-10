# Code viết tay — bản ngắn theo mẫu bạn gửi

Source do tôi biên soạn. Mỗi bài tự chứa code; đọc README để biết yêu cầu đề.

## Server.java
```java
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
```

## Client.java
```java
// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
import java.net.*;
import java.io.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;
public class Client {
    static volatile BufferedImage img;
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Livestream");
            JPanel p = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (img != null) g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
                }
            };
            f.add(p);
            f.setSize(800, 600);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
            new Thread(() -> {
                try (Socket s = new Socket("localhost", 5555)) {
                    s.setSoTimeout(10000);
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeUTF("Please livestream");
                    dos.flush();
                    if (!dis.readUTF().equals("OK")) return;
                    while (true) {
                        dos.writeUTF("Get Video");
                        dos.flush();
                        int n = dis.readInt();
                        if (n <= 0 || n > 10_000_000) throw new IOException("Sai do dai anh");
                        byte[] data = new byte[n];
                        dis.readFully(data);
                        img = ImageIO.read(new ByteArrayInputStream(data));
                        if (img == null) throw new IOException("Anh hong");
                        p.repaint();
                        Thread.sleep(100);
                    }
                } catch (Exception e) { System.out.println(e); }
                finally { SwingUtilities.invokeLater(() -> f.dispose()); }
            }).start();
        });
    }
}
```
