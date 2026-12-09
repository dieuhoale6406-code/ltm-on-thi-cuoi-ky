public class Chuoi {
    public static boolean alphabet(String s) {
        return s != null && s.matches("[a-zA-Z]+");
    }
    public static String reverse(String s) {
        return new StringBuilder(s).reverse().toString();
    }
    public static String solve(String s) {
        return s.toUpperCase(java.util.Locale.ROOT);
    }
}
