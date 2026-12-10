// NGUON: Code on tap tu bien soan theo khung BO Thread/queue; khong phai nguyen van thay.
// BO TRO: adapter JDK HTTP; on giay doc CODE_GIAY.md.
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.util.concurrent.Executors;

public class WebMain {
    public static void main(String[] args) throws Exception {
        String[] workers = args.length == 0 ? new String[]{"localhost:6001"} : args;
        for (String address : workers) {
            String[] parts = address.split(":", 2);
            new BO(parts[0], Integer.parseInt(parts[1])).start();
        }
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new Controller());
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Mo http://localhost:8080");
    }
}
