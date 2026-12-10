// THAM KHAO: chia/ghep anh, cong5556; chi dung voi ServerChiaGoi.
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;

public class ClientChiaGoi extends JFrame implements Runnable {
    volatile BufferedImage image;
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ClientChiaGoi view = new ClientChiaGoi();
                view.setTitle("Chia se man hinh UDP");
                view.setSize(800, 500);
                view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                view.setVisible(true);
                new Thread(view).start();
            }
        });
    }
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5556);
            socket.setSoTimeout(10000);
            byte[] data = "Please livestream".getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length));
            DatagramPacket reply = new DatagramPacket(new byte[100], 100);
            socket.receive(reply);
            if (!new String(reply.getData(), 0, reply.getLength(), "UTF-8").equals("OK")) return;

            socket.setSoTimeout(100);
            byte[] frame = null;
            boolean[] seen = null;
            int received = 0;
            long frameId = -1, started = 0;
            long lastGood = System.nanoTime();
            while (System.nanoTime() - lastGood < 10_000_000_000L) {
                data = "Get Video".getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length));
                long deadline = System.nanoTime() + 100_000_000L;
                while (System.nanoTime() < deadline) {
                    DatagramPacket p = new DatagramPacket(new byte[1020], 1020);
                    try { socket.receive(p); }
                    catch (SocketTimeoutException e) { break; }
                    if (p.getLength() < 20) continue;
                    ByteBuffer b = ByteBuffer.wrap(p.getData(), 0, p.getLength());
                    long id = b.getLong();
                    int length = b.getInt(), index = b.getInt(), count = b.getInt();
                    if (length <= 0 || length > 2_000_000 || count != (length + 999) / 1000
                            || index < 0 || index >= count || id < frameId) continue;
                    int len = Math.min(1000, length - index * 1000);
                    if (p.getLength() != 20 + len) continue;
                    long now = System.nanoTime();
                    if (id > frameId) {
                        frameId = id; frame = new byte[length]; seen = new boolean[count];
                        received = 0; started = now;
                    }
                    if (frame == null) continue; // Frame đã xong hoặc đã bị bỏ.
                    if (now - started > 1_000_000_000L) { frame = null; seen = null; continue; }
                    if (frame.length != length || seen.length != count || seen[index]) continue;
                    b.get(frame, index * 1000, len);
                    seen[index] = true;
                    received++;
                    if (received == count) {
                        BufferedImage next = ImageIO.read(new ByteArrayInputStream(frame));
                        frame = null; seen = null;
                        if (next != null) { image = next; repaint(); lastGood = now; }
                    }
                }
            }
            System.out.println("10s khong co frame hoan chinh");
        } catch (Exception e) { System.out.println("Ket thuc: " + e); }
        finally {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() { dispose(); }
            });
        }
    }
    public void paint(Graphics g) {
        super.paint(g);
        BufferedImage anh = image;
        if (anh != null) g.drawImage(anh, 0, 30, getWidth(), getHeight() - 30, null);
    }
}
