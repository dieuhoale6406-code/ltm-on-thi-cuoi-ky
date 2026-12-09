import java.io.*;
import java.net.*;
import java.util.*;
public class CaroConnection {
    public static void client(String roomCommand) throws Exception {
        try (Socket s = new Socket("localhost", 4567)) {
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            if (roomCommand != null) { out.writeUTF(roomCommand); out.flush(); }
            Thread receiver = new Thread(() -> {
                try { while (true) System.out.println(in.readUTF()); }
                catch (IOException e) { System.out.println("Kết thúc nhận"); }
            });
            receiver.setDaemon(true); receiver.start();
            System.out.println("Nhập: MOVE x y (0..14), hoặc QUIT");
            Scanner scan = new Scanner(System.in);
            while (scan.hasNextLine()) {
                String cmd = scan.nextLine(); out.writeUTF(cmd); out.flush();
                if (cmd.equals("QUIT")) break;
            }
        }
    }
    public static void serve(Socket s, CaroRoom room, boolean watch) throws IOException {
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        DataInputStream in = new DataInputStream(s.getInputStream());
        try {
            room.join(out, watch);
            while (true) {
                String cmd = in.readUTF();
                if (cmd.equals("QUIT")) return;
                String[] a = cmd.split(" ");
                if (a.length != 3 || !a[0].equals("MOVE")) continue;
                try { room.move(out, Integer.parseInt(a[1]), Integer.parseInt(a[2])); }
                catch (NumberFormatException e) { out.writeUTF("ERROR Toa do phai la so"); out.flush(); }
            }
        } finally { room.leave(out); }
    }
}
