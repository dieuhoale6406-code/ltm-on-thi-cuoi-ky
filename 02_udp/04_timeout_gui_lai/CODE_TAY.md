# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.net.*;
import java.util.*;
public class Server {
    public static void main(String[] args) throws Exception {
        // Demo một request id cho mỗi nội dung; cache hữu hạn, không hứa exactly-once vĩnh viễn.
        Map<String, byte[]> cache = new LinkedHashMap<>();
        boolean dropFirst = args.length > 0 && args[0].equals("drop-first");
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String[] parts = new String(p.getData(), 0, p.getLength(), "UTF-8").split("\\|", 2);
                if (parts.length != 2) continue;
                String key = p.getSocketAddress() + ":" + parts[0];
                boolean fresh = !cache.containsKey(key);
                if (fresh) {
                    if (cache.size() >= 1000) cache.remove(cache.keySet().iterator().next());
                    String ketQua = parts[1].toUpperCase();
                    byte[] data = (parts[0] + "|" + ketQua).getBytes("UTF-8");
                    cache.put(key, data);
                }
                if (fresh && dropFirst) continue; // Mô phỏng mất phản hồi lần đầu.
                byte[] reply = cache.get(key);
                socket.send(new DatagramPacket(reply, reply.length, p.getSocketAddress()));
            }
        }
    }
}
```

## Client.java
```java
import java.net.*;
import java.util.UUID;
public class Client {
    public static void main(String[] args) throws Exception {
        String id = UUID.randomUUID().toString();
        byte[] data = (id + "|xin chao").getBytes("UTF-8");
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            for (int attempt = 1; attempt <= 3; attempt++) {
                socket.send(new DatagramPacket(data, data.length));
                long deadline = System.nanoTime() + 500_000_000L;
                while (System.nanoTime() < deadline) {
                    socket.setSoTimeout((int)Math.max(1, (deadline - System.nanoTime()) / 1_000_000));
                    try {
                        DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                        socket.receive(p);
                        String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                        if (reply.startsWith(id + "|")) { System.out.println(reply); return; }
                    } catch (SocketTimeoutException e) { break; }
                }
                System.out.println("Thử lại: " + attempt);
            }
            System.out.println("Không có phản hồi đúng id sau 3 lần");
        }
    }
}
```
