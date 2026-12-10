// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
// BO TRO: HTTP/HTML demo; on viet tay dung Controller Servlet trong CODE_GIAY.md.
// View chỉ dựng HTML từ dữ liệu có sẵn; không kết nối worker, không gọi solve.
public class View {
    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String page(String content, String refresh) {
        return "<!doctype html><html lang='vi'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + refresh + "<title>MVC và TCP Worker</title>"
            + "<style>body{font:18px/1.6 system-ui;max-width:800px;margin:40px auto;padding:20px}"
            + "input,button{font:inherit;padding:8px}code{background:#eee;padding:3px}</style>"
            + "</head><body><h1>MVC → BO → TCP Worker</h1>" + content + "</body></html>";
    }

    public static String form() {
        return page("<p>Nhập n. Worker giả lập xử lý 3 giây rồi trả n × n.</p>"
            + "<form method='post' action='/'><label>n: <input name='n' type='number' "
            + "min='0' max='1000000000' value='12' required></label> <button>Gửi việc</button></form>"
            + "<p>Ví dụ minh họa một người dùng; job lưu trong RAM.</p>", "");
    }

    public static String status(Job job) {
        String state = job.state; // Đọc state trước, rồi mới đọc result khi đã DONE/FAILED.
        boolean finished = state.equals("DONE") || state.equals("FAILED");
        String refresh = finished ? "" : "<meta http-equiv='refresh' content='1;url=/?id=" + job.id + "'>";
        return page("<p>Job: <code>" + job.id + "</code></p>"
            + "<p>Input: " + job.input + " · Worker: " + escape(job.worker) + "</p>"
            + "<p>Trạng thái: <strong>" + state + "</strong></p>"
            + (finished ? "<p>Kết quả: " + escape(job.result) + "</p>"
                        : "<p>Request gửi việc đã trả về. Trang tự gửi GET hỏi lại sau 1 giây.</p>")
            + "<p><a href='/?id=" + job.id + "'>Xem lại trạng thái</a> · <a href='/'>Gửi việc khác</a></p>", refresh);
    }

    public static String error(String message) {
        return page("<p>" + escape(message) + "</p><a href='/'>Về form</a>", "");
    }
}
