public class Client {
    public static void main(String[] args) throws Exception {
        CaroConnection.client(args.length == 0 ? "CREATE p1" : String.join(" ", args));
    }
}
