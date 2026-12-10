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
