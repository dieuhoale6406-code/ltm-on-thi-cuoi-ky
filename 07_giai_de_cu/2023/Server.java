// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.math.BigInteger;
import java.util.ArrayList;

// P3: đề toán khó. TCP trong main/run; dùng modPow có sẵn, không gọi helper riêng.
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new XuLy(s).start();
            }
        }
    }
}
class XuLy extends Thread {
    final Socket s;
    XuLy(Socket s) { this.s = s; }
    public void run() {
        try (s) {
            s.setSoTimeout(10000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            for (int attempt = 0; attempt < 10; attempt++) {
                long n = Long.parseLong(dis.readUTF());
                if (n == 1) return;
                if (n < 2 || n > 1_000_000_000L) {
                    dos.writeUTF("BAD_INPUT");
                    dos.flush(); return;
                }

                // Điều kiện tồn tại căn nguyên thủy: 2,4,p^k,2*p^k (p lẻ nguyên tố).
                long odd = n;
                if (odd % 2 == 0) odd /= 2;
                int factors = 0;
                if (odd % 2 != 0) {
                    for (long p = 3; p <= odd / p; p += 2) {
                        if (odd % p == 0) {
                            factors++;
                            while (odd % p == 0) odd /= p;
                        }
                    }
                    if (odd > 1) factors++;
                }
                boolean exists = n == 2 || n == 4 || (odd % 2 != 0 && factors == 1);
                if (!exists) { dos.writeUTF("NO_SOLUTION");
                dos.flush(); return; }

                // Tính phi(n).
                long phi = n, value = n;
                for (long p = 2; p <= value / p; p++) {
                    if (value % p == 0) {
                        phi -= phi / p;
                        while (value % p == 0) value /= p;
                    }
                }
                if (value > 1) phi -= phi / value;

                ArrayList<Long> primes = new ArrayList<>();
                value = phi;
                for (long p = 2; p <= value / p; p++) {
                    if (value % p == 0) {
                        primes.add(p);
                        while (value % p == 0) value /= p;
                    }
                }
                if (value > 1) primes.add(value);

                long deadline = System.nanoTime() + 800_000_000L;
                long answer = -1;
                BigInteger mod = BigInteger.valueOf(n);
                for (long m = 1; m < n && System.nanoTime() < deadline; m++) {
                    BigInteger base = BigInteger.valueOf(m);
                    if (!base.gcd(mod).equals(BigInteger.ONE)) continue;
                    boolean valid = true;
                    for (long q : primes) {
                        if (base.modPow(BigInteger.valueOf(phi / q), mod).equals(BigInteger.ONE)) {
                            valid = false; break;
                        }
                    }
                    if (valid) { answer = m; break; }
                }
                dos.writeUTF(answer < 0 ? "SEARCH_TIMEOUT" : Long.toString(answer));
                dos.flush();
            }
        } catch (Exception e) { System.out.println("Ket thuc: " + e); }
    }
}
