public class SoNguyenTo {
    public static boolean isPrime(long n) {
        if (n < 2) return false;
        for (long i = 2; i <= n / i; i++) if (n % i == 0) return false;
        return true;
    }
    public static long phi(long n) {
        long result = n;
        for (long p = 2; p <= n / p; p++) {
            if (n % p == 0) {
                while (n % p == 0) n /= p;
                result -= result / p;
            }
        }
        if (n > 1) result -= result / n;
        return result;
    }
}
