// NGUON: Dap an tu bien soan; xem DE_KHUYET_MODULE.md bai 03.
// NGUON: Code on tap tu bien soan theo loi dan cua thay; khong phai code nguyen van.
import java.io.*;
import java.net.*;

public class WorkerServer {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 6001 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        s.setSoTimeout(10000);
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        dos.writeLong(Model.solve(dis.readLong()));
                        dos.flush();
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
