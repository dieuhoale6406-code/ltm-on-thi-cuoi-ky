import java.io.*;
import java.net.*;

// Chương trình riêng để đọc đoạn TCP đơn giản. BO đã viết đoạn này trực tiếp.
public class TCPWorkerClient {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 6001), 3000);
            s.setSoTimeout(10000);
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            out.writeLong(12);
            out.flush();
            if (in.readBoolean()) System.out.println(in.readLong());
            else System.out.println(in.readUTF());
        }
    }
}
