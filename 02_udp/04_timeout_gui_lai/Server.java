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
