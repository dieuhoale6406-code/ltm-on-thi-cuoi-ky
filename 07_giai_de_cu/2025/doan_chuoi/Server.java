import java.io.*;
import java.net.*;
import java.util.Random;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server=new ServerSocket(5000)) {
            while (true) {
                Socket s=server.accept(); new XuLy(s).start();
            }
        }
    }
}

class XuLy extends Thread {
    Socket socket;
    XuLy(Socket socket) { this.socket = socket; }
    public void run() {
        try (Socket s=socket) {
            s.setSoTimeout(10000);
            DataInputStream dis=new DataInputStream(s.getInputStream());
            DataOutputStream dos=new DataOutputStream(s.getOutputStream());
            StringBuilder secret=new StringBuilder(); Random random=new Random();
            String alphabet="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
            for(int i=0;i<30;i++) secret.append(alphabet.charAt(random.nextInt(52)));
            while(true) {
                String guess=dis.readUTF(), reply;
                if (!guess.matches("[a-zA-Z]+")) reply="Khong dung dinh dang";
                else {
                    int c=guess.compareTo(secret.toString());
                    reply=c==0 ? "Chuc mung vi da doan dung" : c>0 ? ">" : "<";
                }
                dos.writeUTF(reply);
                dos.flush();
                if(reply.equals("Chuc mung vi da doan dung")) return;
            }
        } catch(Exception e) { System.out.println("Đóng client: "+e.getMessage()); }
    }
}
