// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Client extends JFrame implements Runnable {
    volatile BufferedImage image;
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Client view = new Client();
                view.setTitle("Chia se man hinh TCP");
                view.setSize(800, 500);
                view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                view.setVisible(true);
                new Thread(view).start();
            }
        });
    }
    public void run() {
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
                int len = dis.readInt();
                if (len < 0 || len > 10_000_000) throw new IOException("Frame qua lon");
                byte[] data = new byte[len];
                dis.readFully(data);
                if (len > 0) {
                    image = ImageIO.read(new ByteArrayInputStream(data));
                    if (image == null) throw new IOException("Anh hong");
                    repaint();
                }
                Thread.sleep(100);
            }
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
