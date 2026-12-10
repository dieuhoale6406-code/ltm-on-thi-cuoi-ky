// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// BAN CO GOI Y: doc Client.java truoc, sau do hoc them phan prefix/lo/hi.
// BIEN THE UDP: cung cach nhap ban phim + goi y voi ban TCP.
import java.net.*;
import java.util.Scanner;
public class ClientGoiY {
    public static void main(String[] args) throws Exception {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        String prefix = ""; // Các ký tự đầu đã xác định đúng.
        int lo = 0, hi = 51; // Khoảng tìm ký tự tiếp theo.
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.setSoTimeout(1000);
            while (true) {
                int mid = (lo + hi + 1) / 2;
                String hint = prefix;
                if (prefix.length() < 30) {
                    hint += alphabet.charAt(mid);
                    while (hint.length() < 30) hint += "A";
                }
                System.out.println("Goi y: " + hint);
                System.out.print("Nhap chuoi (Enter de dung goi y): ");
                if (!sc.hasNextLine()) break;
                String guess = sc.nextLine();
                if (guess.isEmpty()) guess = hint;
                byte[] data = guess.getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Ban demo nhan toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), 5555));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
                if (prefix.length() < 30) {
                    if (reply.equals(">") && hint.compareTo(guess) >= 0) hi = mid - 1;
                    if (reply.equals("<") && hint.compareTo(guess) <= 0) lo = mid;
                    if (lo == hi) {
                        prefix += alphabet.charAt(lo);
                        lo = 0;
                        hi = 51;
                    }
                }
            }
        } catch (SocketTimeoutException e) { System.out.println("Qua 1 giay khong co phan hoi"); }
    }
}
