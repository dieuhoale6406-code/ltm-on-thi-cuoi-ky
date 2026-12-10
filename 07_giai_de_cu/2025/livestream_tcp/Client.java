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
