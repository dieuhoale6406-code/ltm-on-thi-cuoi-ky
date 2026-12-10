// THAM KHAO: chia/ghep anh, cong5556; khong phai ban ngan can thuoc.
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.util.List;

public class ServerChiaGoi {
    static final List<String> blackList = List.of("192.168.10.100", "192.168.10.105");
    static volatile KhungHinh anhMoi;
    public static void main(String[] args) throws Exception {
        new ChupManHinh().start();
        Map<SocketAddress, Long> allowed = new HashMap<>();
        try (DatagramSocket socket = new DatagramSocket(5556)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[100], 100);
                socket.receive(p);
                if (blackList.contains(p.getAddress().getHostAddress())) continue;
                long now = System.currentTimeMillis();
                Iterator<Map.Entry<SocketAddress, Long>> it = allowed.entrySet().iterator();
                while (it.hasNext()) {
                    if (now - it.next().getValue() > 30000) it.remove();
                }
                String str = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println("Nhan: " + str);
                if (str.equals("Please livestream")) {
                    if (allowed.size() >= 1000 && !allowed.containsKey(p.getSocketAddress())) continue;
                    allowed.put(p.getSocketAddress(), now);
                    byte[] data = "OK".getBytes("UTF-8");
                    socket.send(new DatagramPacket(data, data.length, p.getSocketAddress()));
                } else if (str.equals("Get Video") && allowed.containsKey(p.getSocketAddress())) {
                    allowed.put(p.getSocketAddress(), now);
                    KhungHinh anh = anhMoi;
                    if (anh == null || anh.data.length > 2_000_000) continue;
                    int count = (anh.data.length + 999) / 1000;
                    for (int i = 0; i < count; i++) {
                        int len = Math.min(1000, anh.data.length - i * 1000);
                        ByteBuffer b = ByteBuffer.allocate(20 + len);
                        b.putLong(anh.id);
                        b.putInt(anh.data.length);
                        b.putInt(i);
                        b.putInt(count);
                        b.put(anh.data, i * 1000, len);
                        byte[] data = b.array();
                        socket.send(new DatagramPacket(data, data.length, p.getSocketAddress()));
                    }
                }
            }
        }
    }
}
// Giữ id và byte[] trong cùng một đối tượng để không lẫn hai frame.
class KhungHinh {
    final long id;
    final byte[] data;
    KhungHinh(long id, byte[] data) { this.id = id; this.data = data; }
}
class ChupManHinh extends Thread {
    public void run() {
        try {
            Robot robot = new Robot();
            Rectangle area = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            long id = 0;
            while (true) {
                BufferedImage image = robot.createScreenCapture(area);
                BufferedImage small = new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = small.createGraphics();
                g.drawImage(image, 0, 0, 640, 360, null);
                g.dispose();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(small, "jpg", bytes);
                ServerChiaGoi.anhMoi = new KhungHinh(++id, bytes.toByteArray());
                Thread.sleep(100);
            }
        } catch (Exception e) { System.out.println("Khong chup duoc man hinh: " + e); }
    }
}
