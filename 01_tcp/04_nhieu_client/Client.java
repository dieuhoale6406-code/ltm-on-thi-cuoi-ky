import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            // dos.writeUTF(args.length == 0 ? "nhieu client" : args[0]);
            // dos.flush();
            Scanner keyboard = new Scanner(System.in);
            while (keyboard.hasNextLine()) {
                String text = keyboard.nextLine();
                dos.writeUTF(text);
                dos.flush();
                if (text.equals("QUIT")) break;
                System.out.println(dis.readUTF());
            }
        }
    }
}
