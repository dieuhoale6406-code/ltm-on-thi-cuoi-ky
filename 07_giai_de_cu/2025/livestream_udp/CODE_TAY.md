# Livestream UDP — code tay ngắn

**Nguồn:** biến thể tự biên soạn từ TCP12/2025. Đề gốc yêu cầu mô tả chuyển UDP và ưu/nhược, không bắt code UDP.

**Giới hạn có chủ ý:** Server chụp màn hình rồi thu nhỏ160×90, nén JPEG; kiểm tra ảnh không quá60000 byte để gửi **một ảnh/một datagram**. Không cắt cụt ảnh và không gửi nguyên ảnh lớn vào một gói. Đây là bản để học luồng; muốn giữ ảnh lớn thì dùng [bản chia/ghép](README.md#ban-chia-ghep-anh-tham-khao).

Giữ đúng Please livestream→OK, Get Video→ảnh, blacklist, chụp/nén một thread dùng chung và timeout đọc10s. Không cần học Swing cầu kỳ.

## Server.java — nguyên file

Nếu đề cho sẵn hàm capture, dùng đúng hàm đề cho **kèm điều kiện kích thước phù hợp giao thức**. Bản này tự cài đặt capture ngắn bên dưới.
~~~java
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
~~~

allowed giữ IP+cổng đã xin phép. Vòng receive xử lý gói yêu cầu ngắn và gửi ảnh đã có trong cache; chụp/nén nằm ở thread riêng, không làm lại cho mỗi Client. byte[] data=img giữ cùng một frame khi lấy length và gửi.

## Client.java — nguyên file

~~~java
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
~~~

## Chỉ nhớ luồng này

~~~text
Client send "Please livestream" → Server receive → không blacklist: lưu peer, send "OK"
Client receive "OK"
Lặp: Client send "Get Video" → Server send ảnh cache về IP+cổng
     Client receive ảnh → ImageIO.read → repaint → nghỉ100ms
~~~

- UDP đã có ranh giới gói: không writeInt(length)/readFully như TCP trong bản một gói.
- Client connect chỉ đặt peer/lọc gói; UDP vẫn có thể mất/trễ/trùng, không biến thành TCP.
- setLength(60000) trước lần receive tiếp là cần thiết vì lần đầu packet nhận "OK" chỉ dài2byte. Nếu quên đặt lại, lần nhận sau có thể bị cắt còn2byte.
- getLength là số byte thực nhận; không đưa cả buffer60000 byte vào giải mã ảnh.
- Timeout10s là mỗi lần chờ receive; socket không tự phát hiện Client đã tắt. Không có luồng cleanup phiên/TTL trong bản ngắn.
- Vẫn phải có paintComponent; nhận mạng ở main, Swing có luồng vẽ riêng. img volatile để luồng vẽ thấy ảnh mới.
- 60000 là trần payload ứng dụng do bản ôn chọn, không phải MTU hay kích thước an toàn tuyệt đối. Gói lớn vẫn có thể phân mảnh IP/mất; bản ngắn giả định mạng thực hành thuận lợi.

## Nếu đề yêu cầu ảnh lớn/chia gói

Không dùng bản một gói rồi bỏ kiểm tra60000. Viết: chia ảnh → mỗi gói có frameId/index/count → Client lưu theo index, bỏ trùng → đủ mới ghép/giải mã; thiếu thì bỏ frame và xin ảnh mới. Đọc [ServerChiaGoi.java](ServerChiaGoi.java)/[ClientChiaGoi.java](ClientChiaGoi.java), dùng cổng5556 và chỉ ghép đúng cặp. Header20byte của bản đó là lựa chọn bổ sung, không do đề12/2025 quy định.

Đúng câu2 của đề: nêu thay stream/Socket bằng DatagramSocket/Packet, trả về IP+cổng, cách chia/ghép khi ảnh lớn, ưu tiên ảnh mới và đánh đổi mất gói/thứ tự/độ tin cậy. UDP không mặc nhiên luôn nhanh hơn TCP.

Chỉ đọc/sửa source, chưa chạy hay biên dịch.
