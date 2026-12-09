import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept(); new Thread(() -> serve(s)).start();
            }
        }
    }
    static void serve(Socket socket) {
        try (Socket s = socket) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            for (int attempt=0; attempt<10; attempt++) {
                long n = Long.parseLong(in.readUTF());
                if (n == 1) return;
                if (n < 2 || n > 1_000_000_000L) { out.writeUTF("BAD_INPUT"); out.flush(); return; }
                if (!LuyThuaModulo.coCanNguyenThuy(n)) {
                    // Phản hồi mở rộng để demo kết thúc được; đề gốc chỉ cho gửi số.
                    out.writeUTF("NO_SOLUTION"); out.flush(); return;
                }
                long deadline=System.nanoTime()+800_000_000L, answer=-1;
                for (long m=1; m<n && System.nanoTime()<deadline; m++)
                    if (LuyThuaModulo.primitiveRoot(m,n)) { answer=m; break; }
                out.writeUTF(answer < 0 ? "SEARCH_TIMEOUT" : Long.toString(answer)); out.flush();
            }
        } catch (Exception e) { System.out.println("Kết thúc: "+e.getMessage()); }
    }
}
