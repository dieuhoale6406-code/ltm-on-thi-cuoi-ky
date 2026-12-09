import java.net.*;
import java.util.*;
public class Server {
    public static void main(String[] args) throws Exception {
        byte[] frame = new byte[3500];
        for (int i = 0; i < frame.length; i++) frame[i] = (byte)(i % 251);
        long id = 0;
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket request = new DatagramPacket(new byte[100], 100);
                socket.receive(request);
                List<byte[]> parts = FramePackets.split(++id, frame);
                Collections.reverse(parts); // Cố ý gửi ngược thứ tự.
                for (byte[] part : parts) {
                    socket.send(new DatagramPacket(part, part.length, request.getSocketAddress()));
                    socket.send(new DatagramPacket(part, part.length, request.getSocketAddress())); // Gửi trùng.
                }
            }
        }
    }
}
