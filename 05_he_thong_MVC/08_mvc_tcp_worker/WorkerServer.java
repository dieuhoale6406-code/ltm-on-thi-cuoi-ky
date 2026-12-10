import java.io.*;
import java.net.*;

// Chạy trên máy con; mỗi worker lắng nghe một cổng TCP.
public class WorkerServer {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 6001 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Worker dang nghe TCP " + port);
            while (true) {
                Socket socket = server.accept();
                new XuLyWorker(socket).start();
            }
        }
    }

}

class XuLyWorker extends Thread {
    Socket socket;
    XuLyWorker(Socket socket) { this.socket = socket; }
    public void run() {
        try (Socket s = socket) {
            s.setSoTimeout(10000); // Đọc input; không giới hạn thời gian chạy Model.solve.
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            long input = in.readLong();
            long answer;
            try {
                answer = Model.solve(input);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                out.writeBoolean(false); out.writeUTF("Worker bi dung"); out.flush();
                return;
            } catch (RuntimeException e) {
                out.writeBoolean(false); out.writeUTF("Input khong hop le"); out.flush();
                return;
            }
            out.writeBoolean(true);
            out.writeLong(answer);
            out.flush();
        } catch (IOException e) {
            System.err.println("Dong ket noi worker: " + e.getMessage());
        }
    }
}
