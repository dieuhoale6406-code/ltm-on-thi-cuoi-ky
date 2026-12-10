// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// BAN CO GOI Y: doc Client.java truoc, sau do hoc them phan prefix/lo/hi.
import java.io.*;
import java.net.*;
import java.util.Scanner;
public class ClientGoiY {
    public static void main(String[] args) throws Exception {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        String prefix = ""; // Các ký tự đầu đã xác định đúng.
        int lo = 0, hi = 51; // Khoảng tìm ký tự tiếp theo.
        try (Socket s = new Socket("localhost", 5000); Scanner sc = new Scanner(System.in)) {
            s.setSoTimeout(1000); // Chỉ chờ đọc phản hồi; không tính lúc nhập bàn phím.
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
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
                dos.writeUTF(guess);
                dos.flush();
                String reply = dis.readUTF();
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
