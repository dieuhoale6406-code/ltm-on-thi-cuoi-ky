// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
// BO TRO: HTTP/HTML demo; on viet tay dung Controller Servlet trong CODE_GIAY.md.
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.util.*;
import java.util.concurrent.Executors;

public class WebMain {
    public static void main(String[] args) throws Exception {
        List<InetSocketAddress> workers = new ArrayList<>();
        if (args.length == 0) {
            workers.add(new InetSocketAddress("localhost", 6001));
        } else {
            for (String address : args) {
                String[] parts = address.split(":", 2); // IPv4/hostname:port trong ví dụ.
                if (parts.length != 2) throw new IllegalArgumentException("Dung host:port");
                workers.add(new InetSocketAddress(parts[0], Integer.parseInt(parts[1])));
            }
        }
        BO bo = new BO(workers); // Tạo BO dùng chung một lần, không tạo theo từng request.
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", 8080), 0);
        server.createContext("/", new Controller(bo));
        server.setExecutor(Executors.newFixedThreadPool(4)); // Thread HTTP khác thread nền BO.
        server.start();
        System.out.println("Mo http://localhost:8080 - Workers: " + workers);
    }
}
