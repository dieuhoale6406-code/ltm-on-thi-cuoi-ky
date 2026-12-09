import java.io.*;
import java.net.*;
import java.nio.file.*;
public class Server {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) { System.out.println("Server <đường-dẫn-file>"); return; }
        Path file = Path.of(args[0]);
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                try (Socket s = server.accept(); InputStream fileIn = Files.newInputStream(file)) {
                    DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
                    long remaining = Files.size(file);
                    out.writeLong(remaining); // Giao thức: long độ dài + đúng số byte.
                    byte[] buffer = new byte[4096];
                    while (remaining > 0) {
                        int n = fileIn.read(buffer, 0, (int)Math.min(buffer.length, remaining));
                        if (n < 0) throw new EOFException("File bị thay đổi khi truyền");
                        out.write(buffer, 0, n); remaining -= n;
                    }
                    out.flush();
                } catch (IOException e) { System.out.println(e.getMessage()); }
            }
        }
    }
}
