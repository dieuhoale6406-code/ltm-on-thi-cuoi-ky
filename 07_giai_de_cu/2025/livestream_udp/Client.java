// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;

public class Client {
    static volatile BufferedImage img;
    public static void main(String[] args) throws Exception {
        JFrame f = new JFrame("Livestream UDP");
        JPanel p = new JPanel() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
            }
        };
        f.add(p);
        f.setSize(640, 360);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(10000);
            byte[] data = "Please livestream".getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length));
            DatagramPacket packet = new DatagramPacket(new byte[60000], 60000);
            socket.receive(packet);
            if (!new String(packet.getData(), 0, packet.getLength(), "UTF-8").equals("OK")) return;
            f.setVisible(true);
            while (true) {
                data = "Get Video".getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length));
                packet.setLength(60000);
                socket.receive(packet);
                img = ImageIO.read(new ByteArrayInputStream(packet.getData(), 0, packet.getLength()));
                if (img == null) throw new IOException("Anh khong hop le");
                p.repaint();
                Thread.sleep(100);
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
          finally { f.dispose(); }
    }
}
