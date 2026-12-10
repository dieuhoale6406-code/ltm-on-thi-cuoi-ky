// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.time.*;
import java.time.format.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p); // 1. Nhận gói.

                String str = new String(p.getData(), 0, p.getLength(), "UTF-8");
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
                byte[] data = ketQua.getBytes("UTF-8");

                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
            }
        }
    }
}
