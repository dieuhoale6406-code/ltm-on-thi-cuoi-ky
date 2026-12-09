import java.math.BigInteger;
public class TimKiem_va_GoiY {
    // Thứ tự ASCII: A..Z rồi a..z, cùng độ dài 30.
    static final String ABC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    public static final BigInteger MAX = BigInteger.valueOf(52).pow(30).subtract(BigInteger.ONE);
    public static String decode(BigInteger n) {
        char[] a = new char[30];
        for (int i = 29; i >= 0; i--) {
            BigInteger[] qr = n.divideAndRemainder(BigInteger.valueOf(52));
            a[i] = ABC.charAt(qr[1].intValue()); n = qr[0];
        }
        return new String(a);
    }
    public static BigInteger middle(BigInteger lo, BigInteger hi) {
        return lo.add(hi).shiftRight(1);
    }
}
