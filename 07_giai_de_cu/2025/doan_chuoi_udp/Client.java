// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
// BAN CO BAN: chua co goi y; doc them ClientGoiY.java de dap ung phan goi y cua de.
import java.net.*;
import java.util.Scanner;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.setSoTimeout(1000);
            while (sc.hasNextLine()) {
                byte[] data = sc.nextLine().getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
