import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Handler(s).start(); // start(), không gọi run() trực tiếp.
            }
        }
    }
}
class Handler extends Thread {
    final Socket s;
    Handler(Socket s) { this.s = s; }
    public void run() {
        try (Socket closeWhenDone = s) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            String str = in.readUTF();
            String ketQua = str.toUpperCase();
            out.writeUTF(ketQua);
            out.flush();
        } catch (IOException e) { System.out.println("Client rời đi: " + e.getMessage()); }
    }
}
