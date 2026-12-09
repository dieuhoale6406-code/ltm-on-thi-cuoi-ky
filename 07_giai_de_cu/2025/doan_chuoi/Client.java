import java.io.*;
import java.net.*;
import java.math.BigInteger;
public class Client {
    public static void main(String[] args) throws Exception {
        BigInteger lo=BigInteger.ZERO, hi=TimKiem_va_GoiY.MAX;
        try(Socket s=new Socket("localhost",5000)) {
            s.setSoTimeout(1000);
            DataInputStream in=new DataInputStream(s.getInputStream());
            DataOutputStream out=new DataOutputStream(s.getOutputStream());
            while(lo.compareTo(hi)<=0) {
                BigInteger mid=TimKiem_va_GoiY.middle(lo,hi);
                String guess=TimKiem_va_GoiY.decode(mid);
                System.out.println("Gợi ý/gửi: "+guess);
                out.writeUTF(guess); out.flush();
                String reply=in.readUTF();
                if(reply.equals("Chuc mung vi da doan dung")) { System.out.println(reply); return; }
                if(reply.equals(">")) hi=mid.subtract(BigInteger.ONE);
                else if(reply.equals("<")) lo=mid.add(BigInteger.ONE);
                else throw new IOException("Phản hồi lạ: "+reply);
            }
        }
    }
}
