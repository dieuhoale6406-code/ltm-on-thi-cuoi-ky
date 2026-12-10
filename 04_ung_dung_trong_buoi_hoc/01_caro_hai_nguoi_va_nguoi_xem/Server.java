// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;

public class Server {

    public static void main(String[] args) throws Exception {
        CaroRoom room = new CaroRoom();
        try (ServerSocket server = new ServerSocket(4567)) {
            while (true) {
                Socket s = server.accept();
                new XuLy(s, room).start();
            }
        }
    }
}

class XuLy extends Thread {
    final Socket s;
    CaroRoom room;
    XuLy(Socket s, CaroRoom room) { this.s = s; this.room = room; }
    public void run() {
        DataOutputStream dos = null;
        try (s) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            dos = new DataOutputStream(s.getOutputStream());

            room.join(dos, false);
            while (true) {
                String str = dis.readUTF();
                if (str.equals("QUIT")) break;
                String[] a = str.split(" ");
                if (a.length != 3 || !a[0].equals("MOVE")) continue;
                try { room.move(dos, Integer.parseInt(a[1]), Integer.parseInt(a[2])); }
                catch (NumberFormatException e) {
                    synchronized (room) { dos.writeUTF("ERROR Toa do phai la so");
                    dos.flush(); }
                }
            }
        } catch (IOException e) { System.out.println("Client roi di"); }
        finally { if (room != null && dos != null) room.leave(dos); }
    }
}
