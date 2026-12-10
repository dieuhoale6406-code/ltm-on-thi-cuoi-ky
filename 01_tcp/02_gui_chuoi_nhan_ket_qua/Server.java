import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        while (true) {
            try (Socket s = server.accept()) {
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());

                String str = in.readUTF();       // 1. Nhận chuỗi.
                String ketQua = str.toUpperCase(); // 2. Xử lý ngay tại đây.
                out.writeUTF(ketQua);            // 3. Gửi kết quả.
                out.flush();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
