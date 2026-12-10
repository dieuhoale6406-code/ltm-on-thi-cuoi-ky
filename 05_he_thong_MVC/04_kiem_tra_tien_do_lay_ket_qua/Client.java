// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.net.*;
import java.net.http.*;
public class Client {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> submit = client.send(HttpRequest.newBuilder(URI.create("http://localhost:8080/jobs"))
            .POST(HttpRequest.BodyPublishers.ofString("bai tap lap trinh mang")).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST " + submit.statusCode() + " " + submit.body());
        if (submit.statusCode() != 202) return;
        URI status = URI.create("http://localhost:8080" + submit.headers().firstValue("Location").orElseThrow());
        for (int i = 0; i < 30; i++) {
            String body = client.send(HttpRequest.newBuilder(status).GET().build(), HttpResponse.BodyHandlers.ofString()).body();
            System.out.println(body);
            if (body.startsWith("DONE") || body.startsWith("FAILED")) return;
            Thread.sleep(300);
        }
        System.out.println("Dừng polling sau 30 lượt");
    }
}
