public class Chuoi {
    public static void main(String[] args) {
        String str = "xin chao";
        System.out.println(str.toUpperCase());
        System.out.println(new StringBuilder(str).reverse());
        System.out.println(str.matches("[a-zA-Z]+"));
    }
}
