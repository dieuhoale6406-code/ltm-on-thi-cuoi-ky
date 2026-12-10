import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(2000);
            for (String cmd : new String[]{"test", "HELLO", "xin chao", "QUIT"}) {
                byte[] data = cmd.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                System.out.println(cmd + " -> " + new String(p.getData(), 0, p.getLength(), "UTF-8"));
            }
        }
    }
}
