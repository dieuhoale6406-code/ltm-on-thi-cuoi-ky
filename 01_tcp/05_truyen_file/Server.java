// NGUON: Ban on tap tu bien soan; doi sang write/readFully theo yeu cau cua ban.
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept()) {
                    byte[] data = Files.readAllBytes(Path.of(
                        args.length == 0 ? "D:/DUT/KY1NAM3/LTM/LTM_all.pdf" : args[0]));
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeInt(data.length);
                    dos.write(data);
                    dos.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
