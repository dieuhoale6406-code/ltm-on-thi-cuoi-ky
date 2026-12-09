import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
public class Client {
    public static void main(String[] args) throws Exception {
        String id = UUID.randomUUID().toString();
        byte[] data = (id + "|xin chao").getBytes(StandardCharsets.UTF_8);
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
                        String reply = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                        if (reply.startsWith(id + "|")) { System.out.println(reply); return; }
                    } catch (SocketTimeoutException e) { break; }
                }
                System.out.println("Thử lại: " + attempt);
            }
            System.out.println("Không có phản hồi đúng id sau 3 lần");
        }
    }
}
