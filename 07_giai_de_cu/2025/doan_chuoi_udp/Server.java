// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
// BIEN THE UDP do toi chuyen tu de TCP; de chi yeu cau mo ta chuyen giao thuc.
import java.net.*;
import java.util.*;
public class Server {
    public static void main(String[] args) throws Exception {
        Map<SocketAddress, String> secrets = new HashMap<>();
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                SocketAddress peer = p.getSocketAddress();
                if (!secrets.containsKey(peer)) {
                    String secret = "";
                    for (int i = 0; i < 30; i++) secret += alphabet.charAt(random.nextInt(52));
                    secrets.put(peer, secret); // Chỉ tạo lần đầu, không đổi x ở mỗi lần đoán.
                }
                String guess = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String reply;
                if (!guess.matches("[A-Za-z]+")) reply = "Khong dung dinh dang";
                else {
                    int c = guess.compareTo(secrets.get(peer));
                    reply = c == 0 ? "Chuc mung vi da doan dung" : c > 0 ? ">" : "<";
                }
                byte[] data = reply.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                if (reply.equals("Chuc mung vi da doan dung")) secrets.remove(peer);
            }
        }
    }
}
