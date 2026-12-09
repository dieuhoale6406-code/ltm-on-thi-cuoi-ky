import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class Server {
    public static void main(String[] args) throws Exception {
        ScreenFrames.start();
        Map<SocketAddress, Long> allowed = new HashMap<>();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[100], 100); socket.receive(p);
                long now = System.currentTimeMillis();
                allowed.entrySet().removeIf(e -> now - e.getValue() > 30000);
                String cmd = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                if (cmd.equals("Xin phep xem livestream")) {
                    if (allowed.size() >= 1000 && !allowed.containsKey(p.getSocketAddress())) continue;
                    allowed.put(p.getSocketAddress(), now);
                    byte[] ok = "Dong y".getBytes(StandardCharsets.UTF_8);
                    socket.send(new DatagramPacket(ok, ok.length, p.getSocketAddress()));
                } else if (cmd.equals("Nhan hinh anh") && allowed.containsKey(p.getSocketAddress())) {
                    allowed.put(p.getSocketAddress(), now);
                    ScreenFrames.Frame frame = ScreenFrames.latest;
                    if (frame == null) continue;
                    for (byte[] part : FramePackets.split(frame.id(), frame.small()))
                        socket.send(new DatagramPacket(part, part.length, p.getSocketAddress()));
                }
            }
        }
    }
}
