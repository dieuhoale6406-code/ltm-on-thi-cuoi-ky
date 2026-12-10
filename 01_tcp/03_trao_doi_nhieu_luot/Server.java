import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    s.setSoTimeout(10000);
                    DataInputStream in = new DataInputStream(s.getInputStream());
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    while (true) {
                        String request = in.readUTF();
                        if (request.equals("QUIT")) break;
                        String ketQua = request.toUpperCase();
                        out.writeUTF(ketQua);
                        out.flush();
                    }
                } catch (IOException e) { System.out.println("Kết thúc phiên: " + e); }
            }
        }
    }
}
