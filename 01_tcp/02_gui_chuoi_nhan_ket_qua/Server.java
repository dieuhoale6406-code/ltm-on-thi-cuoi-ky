import java.io.*;
import java.net.*;
import java.util.Locale;
public class Server {
    static String solve(String s) { return s.toUpperCase(Locale.ROOT); }
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    DataInputStream in = new DataInputStream(s.getInputStream());
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    out.writeUTF(solve(in.readUTF()));
                    out.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
