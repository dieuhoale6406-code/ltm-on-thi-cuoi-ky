import java.io.*;
import java.net.*;
import java.time.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("TCP 5000: chờ client");
            while (true) {
                try (Socket s = server.accept()) {
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeUTF(LocalDateTime.now().toString());
                    dos.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
