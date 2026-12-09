import java.net.*;
import java.nio.charset.StandardCharsets;
public class Server {
    static String solve(String s) { return NgayThang.ngayTuyetVoi(s); }
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String request = new String(p.getData(), p.getOffset(), p.getLength(), StandardCharsets.UTF_8);
                byte[] reply = solve(request).getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(reply, reply.length, p.getAddress(), p.getPort()));
            }
        }
    }
}
