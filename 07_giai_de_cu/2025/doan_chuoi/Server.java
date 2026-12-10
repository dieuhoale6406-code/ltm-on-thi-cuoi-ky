// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
import java.net.*;
import java.io.*;
import java.util.Random;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
                        String x = "";
                        Random r = new Random();
                        for (int i = 0; i < 30; i++) x += a.charAt(r.nextInt(a.length()));
                        while (true) {
                            String y = dis.readUTF();
                            if (!y.matches("[A-Za-z]+")) dos.writeUTF("Khong dung dinh dang");
                            else if (y.compareTo(x) > 0) dos.writeUTF(">");
                            else if (y.compareTo(x) < 0) dos.writeUTF("<");
                            else {
                                dos.writeUTF("Chuc mung vi da doan dung");
                                dos.flush();
                                break;
                            }
                            dos.flush();
                        }
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
