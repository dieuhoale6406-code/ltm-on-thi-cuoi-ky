import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", 5000), 3000); // Timeout kết nối.
            s.setSoTimeout(1000); // Demo 1s; đề yêu cầu 10s thì đổi 10000.
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF("HELLO"); out.flush();
            System.out.println(new DataInputStream(s.getInputStream()).readUTF());
        } catch (SocketTimeoutException e) { System.out.println("TIMEOUT"); }
          catch (EOFException e) { System.out.println("Server đã đóng kết nối"); }
          catch (IOException e) { System.out.println("Lỗi kết nối: " + e.getMessage()); }
    }
}
