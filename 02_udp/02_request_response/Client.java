import java.net.*;
import java.nio.charset.StandardCharsets;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555); // Lọc peer, không có bắt tay TCP.
            socket.setSoTimeout(2000);
            byte[] data = (args.length == 0 ? "Xin chào" : args[0]).getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(data, data.length));
            DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
            socket.receive(p);
            System.out.println(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
        } catch (SocketTimeoutException e) { System.out.println("TIMEOUT"); }
    }
}
