import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;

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
    Socket socket;
    CaroRoom room;
    boolean watch;
    XuLy(Socket socket, CaroRoom room) { this.socket = socket; this.room = room; }
    public void run() {
        DataOutputStream out = null;
        try (Socket s = socket) {
            out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());

            room.join(out, watch);
            while (true) {
                String str = in.readUTF();
                if (str.equals("QUIT")) break;
                String[] a = str.split(" ");
                if (a.length != 3 || !a[0].equals("MOVE")) continue;
                try { room.move(out, Integer.parseInt(a[1]), Integer.parseInt(a[2])); }
                catch (NumberFormatException e) {
                    synchronized (room) { out.writeUTF("ERROR Toa do phai la so"); out.flush(); }
                }
            }
        } catch (IOException e) { System.out.println("Client roi di"); }
        finally { if (room != null && out != null) room.leave(out); }
    }
}
