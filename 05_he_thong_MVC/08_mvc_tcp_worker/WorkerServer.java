// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;

public class WorkerServer {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 6001 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port)) {
            while (true) {
                Socket s = server.accept();
                new Thread() {
                    public void run() {
                        try (s) {
                            s.setSoTimeout(10000); // Chờ nhận input, không giới hạn solve().
                            DataInputStream dis = new DataInputStream(s.getInputStream());
                            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                            dos.writeLong(Model.solve(dis.readLong()));
                            dos.flush();
                        } catch (Exception e) { System.out.println("Dong ket noi: " + e); }
                    }
                }.start();
            }
        }
    }
}
