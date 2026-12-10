// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 4567)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            String command = args.length == 0 ? "CREATE p1" : String.join(" ", args);
            dos.writeUTF(command);
            dos.flush();
            Thread receiver = new Thread() {
                public void run() {
                    try {
                        while (true) System.out.println(dis.readUTF());
                    } catch (IOException e) { System.out.println("Ket thuc nhan"); }
                }
            };
            receiver.setDaemon(true);
            receiver.start();
            Scanner keyboard = new Scanner(System.in);
            System.out.println("Nhap MOVE x y hoac QUIT");
            while (keyboard.hasNextLine()) {
                String str = keyboard.nextLine();
                dos.writeUTF(str);
                dos.flush();
                if (str.equals("QUIT")) break;
            }
        }
    }
}
