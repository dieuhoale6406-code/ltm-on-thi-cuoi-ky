import java.io.*;
import java.net.*;
import java.util.concurrent.*;
public class Server {
    static final ConcurrentHashMap<String, CaroRoom> rooms = new ConcurrentHashMap<>();
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(4567)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (Socket closeWhenDone = s) {
                        s.setSoTimeout(10000);
                        String[] a = new DataInputStream(s.getInputStream()).readUTF().split(" ");
                        if (a.length != 2 || !a[1].matches("[a-zA-Z0-9]{1,20}")) return;
                        if (!a[0].equals("CREATE") && !a[0].equals("JOIN") && !a[0].equals("WATCH")) return;
                        if (a[0].equals("CREATE")) {
                            synchronized (rooms) {
                                if (rooms.size() >= 100 || rooms.putIfAbsent(a[1], new CaroRoom()) != null) {
                                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                                    out.writeUTF("ERROR Phong ton tai hoac da day"); out.flush(); return;
                                }
                            }
                        }
                        CaroRoom room = rooms.get(a[1]);
                        if (room == null) {
                            DataOutputStream out = new DataOutputStream(s.getOutputStream());
                            out.writeUTF("ERROR Khong co phong"); out.flush(); return;
                        }
                        s.setSoTimeout(0);
                        CaroConnection.serve(s, room, a[0].equals("WATCH"));
                    } catch (Exception e) { System.out.println("Đóng phiên phòng"); }
                }).start();
            }
        }
    }
}
