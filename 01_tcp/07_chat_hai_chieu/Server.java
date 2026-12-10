// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("Dang cho client...");
            try (Socket s = server.accept()) {
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                Scanner keyboard = new Scanner(System.in);
                System.out.println("Da ket noi. Nhap tin nhan; QUIT de thoat.");

                // Thread phu chi nhan, main chi gui.
                new Thread() {
                    public void run() {
                        try {
                            while (true) {
                                String str = dis.readUTF();
                                if (str.equals("QUIT")) break;
                                System.out.println("Client: " + str);
                            }
                        } catch (IOException e) {
                            System.out.println("Da ngat ket noi.");
                        } finally {
                            try { s.close(); }
                            catch (IOException e) { System.out.println(e.getMessage()); }
                            // Ket thuc demo, ke ca khi main dang doi nhap ban phim.
                            System.exit(0);
                        }
                    }
                }.start();

                while (keyboard.hasNextLine()) {
                    String str = keyboard.nextLine();
                    dos.writeUTF(str);
                    dos.flush();
                    if (str.equals("QUIT")) break;
                }
            }
        }
    }
}
