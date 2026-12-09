import java.io.*;
import java.net.*;
import java.util.*;
public class Server {
    static final Set<String> BLACKLIST = Set.of("192.168.10.100", "192.168.10.105");
    public static void main(String[] args) throws Exception {
        ScreenFrames.start();
        try (ServerSocket server = new ServerSocket(5555)) {
            while (true) {
                Socket s = server.accept();
                if (BLACKLIST.contains(s.getInetAddress().getHostAddress())) { s.close(); continue; }
                new Thread(() -> serve(s)).start();
            }
        }
    }
    static void serve(Socket socket) {
        try (Socket s = socket) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
            if (!in.readUTF().equals("Please livestream")) { out.writeUTF("DENY"); out.flush(); return; }
            out.writeUTF("OK"); out.flush();
            while (true) {
                if (!in.readUTF().equals("Get Video")) return;
                ScreenFrames.Frame snapshot = ScreenFrames.latest;
                byte[] bytes = snapshot == null ? new byte[0] : snapshot.full();
                out.writeInt(bytes.length); out.write(bytes); out.flush();
            }
        } catch (IOException e) { System.out.println("Đã dọn client: " + e.getMessage()); }
    }
}
