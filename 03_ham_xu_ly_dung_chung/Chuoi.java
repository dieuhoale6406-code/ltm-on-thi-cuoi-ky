public class Chuoi {
    public static void main(String[] args) {
        String str = "xin chao";
        String inHoa = str.toUpperCase();
        String daoChuoi = new StringBuilder(str).reverse().toString();
        boolean dungAlphabet = str.matches("[a-zA-Z]+");
        System.out.println(inHoa);
        System.out.println(daoChuoi);
        System.out.println(dungAlphabet);
    }
}
