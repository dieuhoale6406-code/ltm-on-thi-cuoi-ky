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
        DataOutputStream dos = null;
        try (Socket s = socket) {
            dos = new DataOutputStream(s.getOutputStream());
            DataInputStream dis = new DataInputStream(s.getInputStream());

            room.join(dos, watch);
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
