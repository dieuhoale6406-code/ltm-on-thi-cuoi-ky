# Bản trực tiếp để luyện viết tay

Server/Client dưới đây là code của chính bài này, không gọi solve/Chuoi/NgayThang. Bài đơn luồng ở main; bài nhiều client có Handler.run. Học từng phía, che source rồi viết lại. Giữ kiểu dữ liệu, thứ tự, độ dài và điều kiện dừng.

## Server.java
```java
import java.net.*;
import java.nio.ByteBuffer;

public class Server {
    public static void main(String[] args) throws Exception {
        byte[] frame = new byte[3500];
        for (int i = 0; i < frame.length; i++) frame[i] = (byte)(i % 251);
        long frameId = 0;
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket request = new DatagramPacket(new byte[100], 100);
                socket.receive(request);
                frameId++;
                int size = 1000;
                int count = (frame.length + size - 1) / size;
                // Cố ý gửi từ cuối lên đầu; mỗi gói gửi 2 lần.
                for (int i = count - 1; i >= 0; i--) {
                    int len = Math.min(size, frame.length - i * size);
                    ByteBuffer b = ByteBuffer.allocate(20 + len);
                    b.putLong(frameId);
                    b.putInt(frame.length);
                    b.putInt(i);
                    b.putInt(count);
                    b.put(frame, i * size, len);
                    byte[] data = b.array();
                    DatagramPacket p = new DatagramPacket(data, data.length, request.getSocketAddress());
                    socket.send(p);
                    socket.send(p);
                }
            }
        }
    }
}
```

## Client.java
```java
import java.net.*;
import java.nio.ByteBuffer;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(1000);
            socket.send(new DatagramPacket(new byte[]{1}, 1));

            byte[] frame = null;
            boolean[] seen = null;
            long frameId = -1;
            int received = 0;
            long deadline = System.nanoTime() + 2_000_000_000L;
            while (System.nanoTime() < deadline) {
                DatagramPacket p = new DatagramPacket(new byte[1020], 1020);
                socket.receive(p);
                if (p.getLength() < 20) continue;
                ByteBuffer b = ByteBuffer.wrap(p.getData(), 0, p.getLength());
                long id = b.getLong();
                int length = b.getInt(), index = b.getInt(), count = b.getInt();
                if (length <= 0 || length > 2_000_000 || count != (length + 999) / 1000
                        || index < 0 || index >= count || id < frameId) continue;
                int len = Math.min(1000, length - index * 1000);
                if (p.getLength() != 20 + len) continue;
                if (id > frameId) {
                    frameId = id; frame = new byte[length]; seen = new boolean[count]; received = 0;
                }
                if (frame == null || frame.length != length || seen.length != count || seen[index]) continue;
                b.get(frame, index * 1000, len);
                seen[index] = true;
                received++;
                if (received == count) {
                    for (int i = 0; i < frame.length; i++)
                        if (frame[i] != (byte)(i % 251)) throw new Exception("Ghep sai");
                    System.out.println("Ghep dung " + frame.length + " byte, bo goi trung");
                    return;
                }
            }
            System.out.println("Het han frame");
        } catch (SocketTimeoutException e) {
            System.out.println("Thieu goi: bo frame");
        }
    }
}
```
