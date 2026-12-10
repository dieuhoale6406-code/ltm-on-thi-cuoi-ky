# Code viết tay — cùng một bản với source

Đây là ví dụ biên soạn của tôi. Đọc README của bài để biết nguồn, trọng tâm và giả định. Không có bản code khác để học thêm.

## Server.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.nio.*;
public class Server {
    public static void main(String[] args) throws Exception {
        byte[] frame = new byte[3500]; // Thay bằng byte[] ảnh nếu đề cho ảnh.
        long frameId = 0;
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[100], 100);
                socket.receive(p);
                frameId++;
                int count = (frame.length + 999) / 1000;
                for (int i = 0; i < count; i++) {
                    int len = Math.min(1000, frame.length - i * 1000);
                    ByteBuffer b = ByteBuffer.allocate(20 + len);
                    b.putLong(frameId);
                    b.putInt(frame.length);
                    b.putInt(i);
                    b.putInt(count);
                    b.put(frame, i * 1000, len);
                    socket.send(new DatagramPacket(b.array(), 20 + len, p.getAddress(), p.getPort()));
                }
            }
        }
    }
}
```

## Client.java
```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.nio.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(2000);
            socket.send(new DatagramPacket(new byte[]{1}, 1));
            byte[] frame = null;
            boolean[] seen = null;
            long frameId = -1;
            int received = 0;
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[1020], 1020);
                socket.receive(p);
                if (p.getLength() < 20) continue;
                ByteBuffer b = ByteBuffer.wrap(p.getData(), 0, p.getLength());
                long id = b.getLong();
                int length = b.getInt(), index = b.getInt(), count = b.getInt();
                if (length <= 0 || length > 2_000_000 || count != (length + 999) / 1000
                        || index < 0 || index >= count) continue;
                int len = Math.min(1000, length - index * 1000);
                if (p.getLength() != 20 + len) continue;
                if (frame == null) { // Gói đầu hợp lệ quyết định frame cần ghép.
                    frameId = id;
                    frame = new byte[length];
                    seen = new boolean[count];
                }
                if (id != frameId || length != frame.length || seen[index]) continue;
                b.get(frame, index * 1000, len); // Chép vào đúng vị trí, không theo thứ tự đến.
                seen[index] = true;
                received++;
                if (received == count) {
                    System.out.println("Ghep du " + frame.length + " byte");
                    return;
                }
            }
        } catch (SocketTimeoutException e) {
            System.out.println("Thieu goi: bo frame");
        }
    }
}
```
