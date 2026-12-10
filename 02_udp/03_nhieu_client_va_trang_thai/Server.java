import java.net.*;
import java.util.*;
public class Server {
    public static void main(String[] args) throws Exception {
        Map<SocketAddress, Long> sessions = new HashMap<>();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                long now = System.currentTimeMillis();
                Iterator<Map.Entry<SocketAddress, Long>> it = sessions.entrySet().iterator();
                while (it.hasNext()) {
                    if (now - it.next().getValue() > 60000) it.remove();
                }
                SocketAddress peer = p.getSocketAddress(); // IP + port phân biệt hai client cùng IP.
                String cmd = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String reply;
                if (cmd.equals("HELLO")) {
                    if (sessions.size() >= 1000 && !sessions.containsKey(peer)) reply = "BUSY";
                    else { sessions.put(peer, now); reply = "OK"; }
                } else if (cmd.equals("QUIT")) { sessions.remove(peer); reply = "BYE"; }
                else if (!sessions.containsKey(peer)) reply = "DENY";
                else { sessions.put(peer, now); reply = cmd.toUpperCase(); }
                byte[] data = reply.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, peer));
            }
        }
    }
}
