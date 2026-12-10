// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
// BAN CO BAN: chua co goi y; doc them ClientGoiY.java de dap ung phan goi y cua de.
import java.net.*;
import java.io.*;
import java.util.Scanner;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000); Scanner sc = new Scanner(System.in)) {
            s.setSoTimeout(1000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            while (sc.hasNextLine()) {
                dos.writeUTF(sc.nextLine());
                dos.flush();
                String reply = dis.readUTF();
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
