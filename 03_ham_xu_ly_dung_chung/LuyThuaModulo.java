public class LuyThuaModulo {
    // mod <= 10^9 nên tích hai phần dư nằm trong long.
    public static long pow(long a, long b, long mod) {
        long r = 1 % mod;
        a %= mod;
        while (b > 0) {
            if ((b & 1) == 1) r = r * a % mod;
            a = a * a % mod;
            b >>= 1;
        }
        return r;
    }
    public static boolean primitiveRoot(long m, long n) {
        if (UCLN.gcd(m, n) != 1) return false;
        long t = SoNguyenTo.phi(n), x = t;
        // Các lũy thừa khác nhau <=> bậc của m bằng phi(n).
        for (long p = 2; p <= x / p; p++) {
            if (x % p == 0) {
                if (pow(m, t / p, n) == 1) return false;
                while (x % p == 0) x /= p;
            }
        }
        return x <= 1 || pow(m, t / x, n) != 1;
    }
    // Kiểm tra ĐÚNG nghĩa đen đề: phi(n) lũy thừa đầu có khác nhau không,
    // kể cả m không nguyên tố cùng nhau với n (VD n=6,m=2 vẫn hợp lệ).
    public static boolean valid(long m, long n) {
        if (n < 2 || n > 1_000_000_000L || m < 0) return false;
        m %= n;
        if (m == 0) return SoNguyenTo.phi(n) == 1;
        long remaining = n, unitMod = 1, transientLength = 0;
        for (long p = 2; p <= remaining / p; p++) {
            if (remaining % p != 0) continue;
            long power = 1; int exponent = 0;
            while (remaining % p == 0) { remaining /= p; power *= p; exponent++; }
            if (m % p != 0) unitMod *= power;
            else {
                long copy = m; int valuation = 0;
                while (copy % p == 0) { copy /= p; valuation++; }
                transientLength = Math.max(transientLength, (exponent + valuation - 1) / valuation);
            }
        }
        if (remaining > 1) {
            if (m % remaining == 0) transientLength = Math.max(transientLength, 1);
            else unitMod *= remaining;
        }
        long order = SoNguyenTo.phi(unitMod), x = order;
        for (long p = 2; p <= x / p; p++) {
            if (x % p != 0) continue;
            while (x % p == 0) x /= p;
            while (order % p == 0 && pow(m, order / p, unitMod) == 1) order /= p;
        }
        if (x > 1) while (order % x == 0 && pow(m, order / x, unitMod) == 1) order /= x;
        return Math.max(0, transientLength - 1) + order >= SoNguyenTo.phi(n);
    }
    public static boolean coCanNguyenThuy(long n) {
        if (n == 2 || n == 4) return true;
        if (n < 2) return false;
        if (n % 2 == 0) n /= 2;
        if (n % 2 == 0) return false;
        int factors = 0;
        for (long p = 3; p <= n / p; p += 2) {
            if (n % p == 0) {
                factors++;
                while (n % p == 0) n /= p;
            }
        }
        if (n > 1) factors++;
        return factors == 1;
    }
}
