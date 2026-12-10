import java.io.*;
import java.net.*;

// Chương trình riêng để đọc đoạn TCP đơn giản. BO đã viết đoạn này trực tiếp.
public class TCPWorkerClient {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 6001), 3000);
            s.setSoTimeout(10000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeLong(12);
            dos.flush();
            if (dis.readBoolean()) System.out.println(dis.readLong());
            else System.out.println(dis.readUTF());
        }
    }
}
