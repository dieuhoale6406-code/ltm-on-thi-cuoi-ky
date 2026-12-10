// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.net.*;
import java.util.*;

public class ClientGoiY {
    public static void main(String[] args) throws Exception {
        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz", prefix = "";
        int lo = 0, hi = 51;
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(1000);
            while (true) {
                int mid = (lo + hi + 1) / 2;
                String hint = prefix.length() == 30 ? prefix
                    : prefix + a.charAt(mid) + "A".repeat(29 - prefix.length());
                System.out.println("Goi y: " + hint + " (Enter de dung)");
                if (!sc.hasNextLine()) break;
                String y = sc.nextLine();
                if (y.isEmpty()) y = hint;
                byte[] data = y.getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
                if (prefix.length() < 30) {
                    if (reply.equals(">") && hint.compareTo(y) >= 0) hi = mid - 1;
                    if (reply.equals("<") && hint.compareTo(y) <= 0) lo = mid;
                    if (lo == hi) { prefix += a.charAt(lo); lo = 0; hi = 51; }
                }
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
