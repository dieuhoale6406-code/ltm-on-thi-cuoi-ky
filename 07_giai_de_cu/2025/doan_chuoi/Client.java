// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.math.BigInteger;
public class Client {
    public static void main(String[] args) throws Exception {
        BigInteger lo=BigInteger.ZERO, hi=BigInteger.valueOf(52).pow(30).subtract(BigInteger.ONE);
        try(Socket s=new Socket("localhost",5000)) {
            s.setSoTimeout(1000);
            DataInputStream dis=new DataInputStream(s.getInputStream());
            DataOutputStream dos=new DataOutputStream(s.getOutputStream());
            while(lo.compareTo(hi)<=0) {
                BigInteger mid=lo.add(hi).divide(BigInteger.valueOf(2));
                String alphabet="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
                char[] chars=new char[30];
                BigInteger value=mid;
                for(int i=29;i>=0;i--) {
                    BigInteger[] parts=value.divideAndRemainder(BigInteger.valueOf(52));
                    chars[i]=alphabet.charAt(parts[1].intValue());
                    value=parts[0];
                }
                String guess=new String(chars);
                System.out.println("Gợi ý/gửi: "+guess);
                dos.writeUTF(guess);
                dos.flush();
                String reply=dis.readUTF();
                if(reply.equals("Chuc mung vi da doan dung")) { System.out.println(reply); return; }
                if(reply.equals(">")) hi=mid.subtract(BigInteger.ONE);
                else if(reply.equals("<")) lo=mid.add(BigInteger.ONE);
                else throw new IOException("Phản hồi lạ: "+reply);
            }
        }
    }
}
