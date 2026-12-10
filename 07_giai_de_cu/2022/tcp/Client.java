import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeUTF(args.length == 0 ? "nhieu client" : args[0]);
            dos.flush();
            System.out.println(dis.readUTF());
        }
    }
}
