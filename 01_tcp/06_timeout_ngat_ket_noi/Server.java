import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        long delay = args.length == 0 ? 0 : Long.parseLong(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> {
                    try (Socket s = socket) {
                        s.setSoTimeout(10000);
                        String cmd = new DataInputStream(s.getInputStream()).readUTF();
                        Thread.sleep(delay);
                        DataOutputStream out = new DataOutputStream(s.getOutputStream());
                        out.writeUTF(cmd.equals("HELLO") ? "OK" : "DENY"); out.flush();
                    } catch (Exception e) { System.out.println("Đã dọn kết nối: " + e); }
                }).start();
            }
        }
    }
}
