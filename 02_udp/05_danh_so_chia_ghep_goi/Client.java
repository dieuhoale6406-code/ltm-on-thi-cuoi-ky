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
