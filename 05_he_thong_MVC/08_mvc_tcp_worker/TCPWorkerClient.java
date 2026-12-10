import java.io.*;
import java.net.*;

// Được thread NỀN của BO gọi; lớp này không phải browser của người dùng.
public class TCPWorkerClient {
    public static long solve(InetSocketAddress worker, long n) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(worker, 3000); // Chờ kết nối tối đa 3s.
            socket.setSoTimeout(10000);  // Demo solve 3s: chờ dữ liệu tối đa 10s/lần đọc.
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            out.writeLong(n);
            out.flush();
            boolean success = in.readBoolean();
            if (!success) throw new IOException(in.readUTF());
            return in.readLong();
        }
    }
}
