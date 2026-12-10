// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
// BAN CO BAN: phan goi y de dat du yeu cau nam trong ClientGoiY.java.
import java.net.*;
import java.util.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(1000);
            while (sc.hasNextLine()) {
                byte[] data = sc.nextLine().getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
