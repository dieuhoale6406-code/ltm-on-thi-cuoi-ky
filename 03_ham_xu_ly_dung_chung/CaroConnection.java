import java.io.*;
import java.net.*;
import java.util.*;
public class CaroConnection {
    public static void client(String roomCommand) throws Exception {
        try (Socket s = new Socket("localhost", 4567)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            if (roomCommand != null) { dos.writeUTF(roomCommand);
            dos.flush(); }
            Thread receiver = new Thread(() -> {
                try { while (true) System.out.println(dis.readUTF()); }
                catch (IOException e) { System.out.println("Kết thúc nhận"); }
            });
            receiver.setDaemon(true); receiver.start();
            System.out.println("Nhập: MOVE x y (0..14), hoặc QUIT");
            Scanner scan = new Scanner(System.in);
            while (scan.hasNextLine()) {
                String cmd = scan.nextLine(); dos.writeUTF(cmd);
                dos.flush();
                if (cmd.equals("QUIT")) break;
            }
        }
    }
    public static void serve(Socket s, CaroRoom room, boolean watch) throws IOException {
        DataInputStream dis = new DataInputStream(s.getInputStream());
        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
        try {
            room.join(dos, watch);
            while (true) {
                String cmd = dis.readUTF();
                if (cmd.equals("QUIT")) return;
                String[] a = cmd.split(" ");
                if (a.length != 3 || !a[0].equals("MOVE")) continue;
                try { room.move(dos, Integer.parseInt(a[1]), Integer.parseInt(a[2])); }
                catch (NumberFormatException e) { dos.writeUTF("ERROR Toa do phai la so");
                dos.flush(); }
            }
        } finally { room.leave(dos); }
    }
}
