// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.net.*;
import java.util.*;

public class Server {
    public static void main(String[] args) throws Exception {
        Map<SocketAddress, String> secrets = new HashMap<>();
        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random r = new Random();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                SocketAddress peer = p.getSocketAddress();
                String x = secrets.get(peer);
                if (x == null) {
                    x = "";
                    for (int i = 0; i < 30; i++) x += a.charAt(r.nextInt(52));
                    secrets.put(peer, x);
                }
                String y = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String reply = !y.matches("[A-Za-z]+") ? "Khong dung dinh dang"
                    : y.compareTo(x) > 0 ? ">" : y.compareTo(x) < 0 ? "<"
                    : "Chuc mung vi da doan dung";
                byte[] data = reply.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                if (reply.equals("Chuc mung vi da doan dung")) secrets.remove(peer);
            }
        }
    }
}
