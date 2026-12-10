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
