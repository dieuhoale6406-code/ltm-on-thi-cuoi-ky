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
