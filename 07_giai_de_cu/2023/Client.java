import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        long n = args.length == 0 ? 14 : Long.parseLong(args[0]);
        try (Socket s=new Socket("localhost",5000)) {
            s.setSoTimeout(1000);
            DataInputStream in=new DataInputStream(s.getInputStream());
            DataOutputStream out=new DataOutputStream(s.getOutputStream());
            for (int attempt=0;attempt<10;attempt++) {
                out.writeUTF(Long.toString(n)); out.flush();
                String reply=in.readUTF();
                if (!reply.matches("[0-9]+")) { System.out.println(reply); return; }
                long m=Long.parseLong(reply);
                if (LuyThuaModulo.valid(m,n)) {
                    System.out.println("So "+m+" gui ve hop le");
                    out.writeUTF("1"); out.flush(); return;
                }
                System.out.println("So "+m+" gui ve khong hop le");
            }
        }
    }
}
