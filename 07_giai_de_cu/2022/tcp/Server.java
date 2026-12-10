// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Handler(s).start(); // start(), không gọi run() trực tiếp.
            }
        }
    }
}
class Handler extends Thread {
    final Socket s;
    Handler(Socket s) { this.s = s; }
    public void run() {
        try (s) {
            s.setSoTimeout(10000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            String str = dis.readUTF();
            String ketQua;
            DateTimeFormatter f = DateTimeFormatter
                    .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
            try {
                if (!str.matches("\\d{2}/\\d{2}/\\d{4}")) throw new IllegalArgumentException();
                LocalDate ngay = LocalDate.parse(str, f);
                if (ngay.getYear() < 1) throw new IllegalArgumentException();
                int[] a = {ngay.getDayOfMonth(), ngay.getMonthValue(), ngay.getYear()};
                boolean tatCaNguyenTo = true;
                for (int n : a) {
                    if (n < 2) tatCaNguyenTo = false;
                    for (int i = 2; i <= n / i; i++) {
                        if (n % i == 0) { tatCaNguyenTo = false; break; }
                    }
                }
                if (tatCaNguyenTo) ketQua = "Day la 1 ngay tuyet voi";
                else ketQua = "Ngay binh thuong";
            } catch (RuntimeException e) {
                ketQua = "Khong dung dinh dang";
            }
            dos.writeUTF(ketQua);
            dos.flush();
        } catch (IOException e) { System.out.println("Client rời đi: " + e.getMessage()); }
    }
}
