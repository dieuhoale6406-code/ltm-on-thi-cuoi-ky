public class UCLN {
    // Miền bài thi: số không âm <= 10^9.
    public static long gcd(long a, long b) {
        while (b != 0) { long r = a % b; a = b; b = r; }
        return a;
    }
}
