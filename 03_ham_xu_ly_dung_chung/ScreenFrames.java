import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
public class ScreenFrames {
    public record Frame(long id, byte[] full, byte[] small) {}
    public static volatile Frame latest;
    public static void start() {
        Thread capture = new Thread(() -> {
            try {
                Robot robot = new Robot();
                Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
                long id = 0;
                while (!Thread.currentThread().isInterrupted()) {
                    BufferedImage image = robot.createScreenCapture(area);
                    BufferedImage small = new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = small.createGraphics();
                    g.drawImage(image, 0, 0, 640, 360, null); g.dispose();
                    latest = new Frame(++id, jpeg(image), jpeg(small)); // Công bố nguyên snapshot.
                    Thread.sleep(100); // Khoảng 10 FPS, một producer cho mọi client.
                }
            } catch (Exception e) { System.err.println("Không chụp được màn hình: " + e); }
        });
        capture.setDaemon(true); capture.start();
    }
    static byte[] jpeg(BufferedImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", bytes); return bytes.toByteArray();
    }
}
