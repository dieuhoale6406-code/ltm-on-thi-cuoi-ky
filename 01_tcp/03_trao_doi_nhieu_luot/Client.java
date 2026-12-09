import java.io.*;
import java.net.*;
import java.util.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                String text = keyboard.nextLine();
                out.writeUTF(text); out.flush();
                if (text.equals("QUIT")) break; // QUIT không có phản hồi.
                System.out.println(in.readUTF());
            }
        }
    }
}
