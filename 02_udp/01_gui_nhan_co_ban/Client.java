import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] data = "Xin chào".getBytes("UTF-8");
            socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
        }
    }
}
