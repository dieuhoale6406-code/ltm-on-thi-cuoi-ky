// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class HttpRaw {
    public static void main(String[] args)throws Exception {
        String host=args.length==0?"example.com":args[0];
        if(!host.matches("[a-zA-Z0-9.-]+"))throw new IllegalArgumentException();
        System.out.println(InetAddress.getByName(host).getHostAddress());
        try(Socket s=new Socket()) {
            s.connect(new InetSocketAddress(host,80),3000);s.setSoTimeout(3000);
            OutputStream out=s.getOutputStream();
            out.write(("GET / HTTP/1.1\r\nHost: "+host+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.flush();
            BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8));
            String line;while((line=in.readLine())!=null)System.out.println(line);
        }
    }
}
