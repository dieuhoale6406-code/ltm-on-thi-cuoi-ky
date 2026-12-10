import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    static ConcurrentHashMap<String, CaroRoom> rooms = new ConcurrentHashMap<>();
    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(4567)) {
            while (true) {
                Socket s = server.accept();
                new XuLy(s, null).start();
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
            s.setSoTimeout(10000);
            String[] first = dis.readUTF().split(" ");
            if (first.length != 2 || !first[1].matches("[a-zA-Z0-9]{1,20}")) return;
            String command = first[0], name = first[1];
            if (!command.equals("CREATE") && !command.equals("JOIN") && !command.equals("WATCH")) return;
            if (command.equals("CREATE")) {
                synchronized (Server.rooms) {
                    if (Server.rooms.size() >= 100 || Server.rooms.putIfAbsent(name, new CaroRoom()) != null) {
                        dos.writeUTF("ERROR Phong ton tai hoac da day");
                        dos.flush(); return;
                    }
                }
            }
            room = Server.rooms.get(name);
            if (room == null) { dos.writeUTF("ERROR Khong co phong");
            dos.flush(); return; }
            watch = command.equals("WATCH");
            s.setSoTimeout(0);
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
