// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
public class Server {
    static final JobService jobs = new JobService();
    static void reply(HttpExchange x, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        x.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = x.getResponseBody()) { out.write(bytes); }
    }
    public static void main(String[] args) throws Exception {
        // Demo console HTTP: user cố định alice. Bản có session xem web-servlet/.
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/jobs", x -> {
            try {
                if (x.getRequestMethod().equals("POST") && x.getRequestURI().getPath().equals("/jobs")) {
                    byte[] input = x.getRequestBody().readNBytes(4097);
                    if (input.length > 4096) { reply(x, 413, "Du lieu qua lon"); return; }
                    JobService.Job job = jobs.submit("alice", new String(input, StandardCharsets.UTF_8));
                    x.getResponseHeaders().set("Location", "/jobs/" + job.id);
                    reply(x, 202, job.id);
                } else if (x.getRequestMethod().equals("GET") && x.getRequestURI().getPath().startsWith("/jobs/")) {
                    String id = x.getRequestURI().getPath().substring(6);
                    JobService.Job job = jobs.find(id, "alice");
                    if (job == null) { reply(x, 404, "Khong tim thay"); return; }
                    String state = job.state;
                    reply(x, 200, state + ((state.equals("DONE") || state.equals("FAILED")) ? "\n" + job.result : ""));
                } else reply(x, 405, "POST /jobs hoac GET /jobs/id");
            } catch (RejectedExecutionException e) { reply(x, 503, "BUSY: thu lai sau"); }
            finally { x.close(); }
        });
        server.setExecutor(Executors.newFixedThreadPool(4)); server.start();
        System.out.println("HTTP http://localhost:8080/jobs");
    }
}
