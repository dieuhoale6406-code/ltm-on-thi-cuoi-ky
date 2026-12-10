import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 4567)) {
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            String command = args.length == 0 ? "CREATE p1" : String.join(" ", args);
            out.writeUTF(command); out.flush();
            Thread receiver = new Thread() {
                public void run() {
                    try {
                        while (true) System.out.println(in.readUTF());
                    } catch (IOException e) { System.out.println("Ket thuc nhan"); }
                }
            };
            receiver.setDaemon(true);
            receiver.start();
            Scanner keyboard = new Scanner(System.in);
            System.out.println("Nhap MOVE x y hoac QUIT");
            while (keyboard.hasNextLine()) {
                String str = keyboard.nextLine();
                out.writeUTF(str); out.flush();
                if (str.equals("QUIT")) break;
            }
        }
    }
}
