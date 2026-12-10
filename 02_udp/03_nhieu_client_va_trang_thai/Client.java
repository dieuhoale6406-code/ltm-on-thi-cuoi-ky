// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.util.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.setSoTimeout(2000);
            while (true) {
                String str = sc.nextLine();
                if (str.equals("QUIT")) break;
                byte[] data = str.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                System.out.println(new String(p.getData(), 0, p.getLength(), "UTF-8"));
            }
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
