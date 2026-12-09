import java.net.*;
import java.nio.charset.StandardCharsets;
public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                System.out.println(new String(p.getData(), p.getOffset(), p.getLength(), StandardCharsets.UTF_8));
            }
        }
    }
}
