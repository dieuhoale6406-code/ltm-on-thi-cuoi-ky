import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(10000);
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    while (true) {
                        String request = dis.readUTF();
                        if (request.equals("QUIT")) break;
                        dos.writeUTF(request.toUpperCase());
                        dos.flush();
                    }
                } catch (IOException e) { System.out.println("Kết thúc phiên: " + e); }
            }
        }
    }
}
