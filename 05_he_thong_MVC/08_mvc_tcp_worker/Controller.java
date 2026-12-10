
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
// BO TRO: HTTP/HTML demo; on viet tay dung Controller Servlet trong CODE_GIAY.md.
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.RejectedExecutionException;

// HttpHandler đóng vai Controller; không cần cài Tomcat để xem ví dụ này.
public class Controller implements HttpHandler {
    private final BO bo;

    public Controller(BO bo) {
        this.bo = bo;
    }

    private static Map<String, String> parse(String form) {
        Map<String, String> values = new HashMap<>();
        for (String pair : form.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2)
                values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return values;
    }

    private static void reply(HttpExchange request, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        request.getResponseHeaders().set("Cache-Control", "no-store");
        request.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = request.getResponseBody()) {
            out.write(bytes);
        }
    }

    public void handle(HttpExchange request) throws IOException {
        try {
            if (!request.getRequestURI().getPath().equals("/")) {
                reply(request, 404, View.error("Không tìm thấy trang"));
                return;
            }
            if (request.getRequestMethod().equals("POST")) {
                byte[] body = request.getRequestBody().readNBytes(1025);
                if (body.length > 1024) {
                    reply(request, 413, View.error("Input quá dài"));
                    return;
                }
                String value = parse(new String(body, StandardCharsets.UTF_8)).get("n");
                if (value == null || !value.matches("[0-9]{1,10}")) {
                    reply(request, 400, View.error("n phải là số nguyên từ 0 đến 10^9"));
                    return;
                }
                Job job = bo.submit(Long.parseLong(value));
                request.getResponseHeaders().set("Location", "/?id=" + job.id);
                request.sendResponseHeaders(303, -1); // Browser GET trạng thái, không đợi Worker.
            } else if (request.getRequestMethod().equals("GET")) {
                String query = request.getRequestURI().getRawQuery();
                String id = query == null ? null : parse(query).get("id");
                if (id == null) {
                    reply(request, 200, View.form());
                    return;
                }
                if (id.isEmpty()) {
                    reply(request, 400, View.error("Thiếu mã công việc"));
                    return;
                }
                Job job = bo.find(id);
                if (job == null) {
                    reply(request, 404, View.error("Không tìm thấy job"));
                    return;
                }
                reply(request, 200, View.status(job)); // Chỉ xem, không solve lại.
            } else {
                reply(request, 405, View.error("Chỉ hỗ trợ GET và POST"));
            }
        } catch (RejectedExecutionException e) {
            reply(request, 503, View.error("Server bận hoặc kho kết quả đầy; thử lại sau"));
        } catch (IllegalArgumentException e) {
            reply(request, 400, View.error("Input không hợp lệ"));
        } finally {
            request.close();
        }
    }
}
