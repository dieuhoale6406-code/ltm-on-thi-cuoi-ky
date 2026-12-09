import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF(args.length == 0 ? "nhieu client" : args[0]); out.flush();
            System.out.println(new DataInputStream(s.getInputStream()).readUTF());
        }
    }
}
