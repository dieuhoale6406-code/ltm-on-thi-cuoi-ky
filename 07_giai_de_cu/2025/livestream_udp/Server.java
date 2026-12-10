// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;

public class Server {
    static String[] blackList = {"192.168.10.100", "192.168.10.105"};
    static volatile byte[] img;
    public static void main(String[] args) throws Exception {
        Robot r = new Robot();
        img = capture(r);
        new Thread(() -> {
            try {
                while (true) { img = capture(r); Thread.sleep(100); }
            } catch (Exception e) { System.out.println(e); }
        }).start();
        Set<SocketAddress> allowed = new HashSet<>();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[100], 100);
                socket.receive(p);
                if (Arrays.asList(blackList).contains(p.getAddress().getHostAddress())) continue;
                String req = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println("Client: " + req);
                if (req.equals("Please livestream")) {
                    allowed.add(p.getSocketAddress());
                    byte[] data = "OK".getBytes("UTF-8");
                    socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                } else if (req.equals("Get Video") && allowed.contains(p.getSocketAddress())) {
                    byte[] data = img;
                    socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                }
            }
        }
    }
    static byte[] capture(Robot r) throws Exception {
        Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        BufferedImage small = new BufferedImage(160, 90, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = small.createGraphics();
        g.drawImage(r.createScreenCapture(area), 0, 0, 160, 90, null);
        g.dispose();
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        ImageIO.write(small, "jpg", b);
        if (b.size() > 60000) throw new IOException("Anh qua lon cho ban mot goi");
        return b.toByteArray();
    }
}
