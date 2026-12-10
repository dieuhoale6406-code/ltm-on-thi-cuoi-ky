import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        while (true) {
            try (Socket s = server.accept()) {
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());

                dos.writeUTF(dis.readUTF().toUpperCase()); // Nhận chuỗi, Xử lý và Gửi kết quả.
                dos.flush();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
