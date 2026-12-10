// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.math.BigInteger;

// P3: phần toán dài vì phải đúng cả khi gcd(m,n) khác 1.
public class Client {
    public static void main(String[] args) throws Exception {
        long n = args.length == 0 ? 14 : Long.parseLong(args[0]);
        if (n < 2 || n > 1_000_000_000L) throw new IllegalArgumentException();
        long phi = n, value = n;
        for (long p = 2; p <= value / p; p++) {
            if (value % p == 0) {
                phi -= phi / p;
                while (value % p == 0) value /= p;
            }
        }
        if (value > 1) phi -= phi / value;

        try (Socket s = new Socket("localhost", 5000)) {
            s.setSoTimeout(1000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            for (int attempt = 0; attempt < 10; attempt++) {
                dos.writeUTF(Long.toString(n));
                dos.flush();
                String reply = dis.readUTF();
                if (!reply.matches("[0-9]+")) { System.out.println(reply); return; }
                long m = Long.parseLong(reply) % n;
                boolean valid;
                if (m == 0) valid = phi == 1;
                else {
                    // Tách modulo thành phần cùng nguyên tố và phần đi vào 0.
                    long remaining = n, unitMod = 1, transientLength = 0;
                    for (long p = 2; p <= remaining / p; p++) {
                        if (remaining % p != 0) continue;
                        long power = 1;
                        int exponent = 0;
                        while (remaining % p == 0) { remaining /= p; power *= p; exponent++; }
                        if (m % p != 0) unitMod *= power;
                        else {
                            long copy = m;
                            int valuation = 0;
                            while (copy % p == 0) { copy /= p; valuation++; }
                            transientLength = Math.max(transientLength, (exponent + valuation - 1) / valuation);
                        }
                    }
                    if (remaining > 1) {
                        if (m % remaining == 0) transientLength = Math.max(transientLength, 1);
                        else unitMod *= remaining;
                    }

                    long order = unitMod;
                    value = unitMod;
                    for (long p = 2; p <= value / p; p++) {
                        if (value % p == 0) {
                            order -= order / p;
                            while (value % p == 0) value /= p;
                        }
                    }
                    if (value > 1) order -= order / value;
                    value = order;
                    BigInteger base = BigInteger.valueOf(m), mod = BigInteger.valueOf(unitMod);
                    for (long p = 2; p <= value / p; p++) {
                        if (value % p != 0) continue;
                        while (value % p == 0) value /= p;
                        while (order % p == 0 && base.modPow(BigInteger.valueOf(order / p), mod).equals(BigInteger.ONE))
                            order /= p;
                    }
                    if (value > 1) {
                        while (order % value == 0 && base.modPow(BigInteger.valueOf(order / value), mod).equals(BigInteger.ONE))
                            order /= value;
                    }
                    valid = Math.max(0, transientLength - 1) + order >= phi;
                }
                if (valid) {
                    System.out.println("So " + m + " gui ve hop le");
                    dos.writeUTF("1");
                    dos.flush(); return;
                }
                System.out.println("So " + m + " gui ve khong hop le");
            }
        }
    }
}
