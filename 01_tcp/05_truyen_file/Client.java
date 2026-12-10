// NGUON: Ban on tap tu bien soan; doi sang write/readFully theo yeu cau cua ban.
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            byte[] data = new byte[dis.readInt()];
            dis.readFully(data);
            Files.write(Path.of(args.length == 0 ? "received-file.bin" : args[0]), data);
        }
    }
}
