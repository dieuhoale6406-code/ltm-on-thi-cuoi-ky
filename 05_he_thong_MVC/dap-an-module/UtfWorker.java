// NGUON: Dap an tu bien soan; xem DE_KHUYET_MODULE.md bai 09.
import java.io.*;
import java.net.*;

public class UtfWorker {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(6000)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        s.setSoTimeout(10000);
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        String id = dis.readUTF();
                        String resultKey = FileModel.solve(dis.readUTF());
                        dos.writeUTF(id);
                        dos.writeUTF(resultKey);
                        dos.flush();
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
