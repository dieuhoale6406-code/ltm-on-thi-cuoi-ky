import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.swing.*;
import javax.imageio.ImageIO;
public class ScreenView extends JFrame {
    private BufferedImage image;
    public ScreenView() {
        super("LTM - chia sẻ màn hình");
        setContentPane(new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image != null) g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            }
        });
        setSize(800, 500); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setVisible(true);
    }
    public void showFrame(byte[] bytes) throws IOException {
        BufferedImage next = ImageIO.read(new ByteArrayInputStream(bytes)); // Decode ngoài EDT.
        if (next == null) throw new IOException("Ảnh không hợp lệ");
        SwingUtilities.invokeLater(() -> { image = next; repaint(); });
    }
}
