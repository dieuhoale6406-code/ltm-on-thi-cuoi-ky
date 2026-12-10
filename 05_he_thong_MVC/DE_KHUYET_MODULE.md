# 24 đề khuyết nguyên module MVC

**Bản queue mới:** Controller enqueue rồi trả ngay; BO extends Thread đã start một lần, queue.take→TCP→lưu kết quả. Học [code đầy đủ](08_mvc_tcp_worker/CODE_GIAY.md) hoặc [HTML](luyen-dien-module.html).

Tham khảo mục5/Bài8 của [Google Doc bạn gửi](https://docs.google.com/document/d/10QwtqPrYEiVPdWRRfFoLEU92W5gNnV3vAV3yZgqPITI/edit). Các lời giải dưới do tôi biên soạn, không phải nguyên văn thầy. Task trong tài liệu tương ứng Job khai báo đầy đủ ở đây. TCP và lưu trạng thái không bị giấu trong helper chưa có source.

Ưu tiên01–05; bài02 hiện viết **nguyên BO.run**, không còn submit mở Thread theo từng request. Bản primary không giới hạn100job/luân phiên endpoint. Bài06 đổi bước TCP thành Model local. Nhóm UTF/PDF là biến thể khi đề hỏi, không cần thuộc tất cả cho câu cơ bản.

Nguồn tham khảo: lời dặn ba ý thầy; dạng request lâu các đề2021/2023/2024/05-2025; giao thức UTF của bộ5 đề luyện Word; nhóm PDF từ ThucHanh_Code_DeTrong. Tất cả bài khuyết và code lời giải là phần tôi biên soạn. Đề12-2025 là livestream/chuyển UDP, không có câu MVC để chép.

Mỗi bài độc lập; đề cho module nào giữ chữ ký/kiểu dữ liệu và viết trọn module đó. Queue RAM unbounded của bản chính chưa quản lý quá tải hay lưu DB/owner. Worker queue nội bộ trong PDF khác Worker TCP máy con.

## Mục lục

- 01. POST: nộp việc và trả sớm — Nguyên method doPost
- 02. BO: lấy việc từ queue và gọi TCP — Nguyên method run
- 03. Worker: nguyên lớp TCP Server sống lâu — Nguyên file WorkerServer.java
- 04. GET: tra trạng thái, không làm lại — Nguyên method doGet
- 05. View: nguyên JSP tự hỏi đến khi xong — Nguyên file trang_thai.jsp
- 06. BO queue: xử lý ngay ở Web, không TCP — Nguyên method run, biến thể local
- 07. Đề chỉ khuyết module TCP Client — Nguyên method call
- 08. Xuly: UTF id/key, kiểm tra phản hồi — Nguyên method run
- 09. Worker UTF: nguyên file máy con — Nguyên file UtfWorker.java
- 10. BO.nop: QUEUED rồi start Xuly — Nguyên method nop
- 11. Chọn Worker khi nhiều POST — Nguyên method chonWorker
- 12. 50 POST: giới hạn2 việc, queue10 — Nguyên method nop dùng pool
- 13. BO: tên file upload không đè nhau — Nguyên method buildInputPath
- 14. BO: tên file kết quả riêng từng job — Nguyên method buildOutputPath
- 15. BO: chạy tác vụ không lẫn dữ liệu — Nguyên method processTask
- 16. Listener: khởi tạo queue50 và3 Worker — Nguyên method contextInitialized
- 17. Listener: dừng Worker khi redeploy — Nguyên method contextDestroyed
- 18. Worker: file lỗi vẫn tiếp tục lấy việc — Nguyên method run
- 19. POST upload: lưu file, offer rồi PRG — Nguyên method doPost
- 20. GET: chỉ chủ sở hữu xem được — Nguyên method doGet
- 21. PDF View: nguyên JSP dừng đúng trạng thái — Nguyên file job_status.jsp
- 22. DAO: tìm đúng id và chủ sở hữu — Nguyên method findJobByIdAndUser
- 23. DAO: INSERT PENDING an toàn đa luồng — Nguyên method insertPending
- 24. DAO: cập nhật đúng job, không nhầm dữ liệu — Nguyên method updateStatus

## Job và Model nhóm I đã cho

~~~java
// NGUON: Code on tap tu bien soan theo khung BO Thread/queue; khong phai nguyen van thay.
import java.util.UUID;

public class Job {
    public final String id = UUID.randomUUID().toString();
    public final long input;
    public volatile String state = "PENDING", result = "";
    public Job(long input) { this.input = input; }
}
~~~

~~~java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
// Nghiệp vụ lớn nằm ở Worker, không chạy trực tiếp trong Controller.
public class Model {
    public static long solve(long n) throws InterruptedException {
        if (n < 0 || n > 1_000_000_000L) {
            throw new IllegalArgumentException("n phai tu 0 den 10^9");
        }
        Thread.sleep(3000); // Giả lập việc lâu; demo 3s thay vì vài phút.
        return n * n;       // Phép bình phương chỉ để kết quả dễ đối chiếu.
    }
}
~~~

## 01. POST: nộp việc và trả sớm

**Nhóm:** I. MVC–TCP Worker cơ bản · Mức1/3 · **Thiếu:** Nguyên method doPost

Viết toàn bộ doPost: đọc n, BO.submit một lần và redirect sang status; n sai400. BO đã chạy nền từ lúc bật app.

**Nguồn:** Tự biên soạn từ ba ý thầy bạn chép trong chat; không phải đề chính thức.

**Đã cho:**

~~~text
JobsServlet extends HttpServlet, mapping /jobs. Dùng BO.submit static; không có field BO tạo mới theo request.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên method dopost, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
    try {
        Job job = BO.submit(Long.parseLong(req.getParameter("n")));
        resp.sendRedirect(req.getContextPath() + "/jobs?id=" + job.id);
    } catch (IllegalArgumentException e) { resp.sendError(400); }
}
~~~

- [ ] Có chữ ký và toàn thân doPost
- [ ] BO.submit chỉ enqueue, không solve/TCP/join trong request
- [ ] Redirect GET kèm job.id
- [ ] Sai n trả400

Controller chỉ nộp queue rồi chuyển View. Không còn catch503 cho cap100 đã bỏ.

</details>

## 02. BO: lấy việc từ queue và gọi TCP

**Nhóm:** I. MVC–TCP Worker cơ bản · Mức2/3 · **Thiếu:** Nguyên method run

Viết nguyên run của BO extends Thread: lấy Job, RUNNING, gọi Worker TCP, lưu result rồi DONE; lỗi một job FAILED và tiếp tục vòng lặp; queue bị interrupt thì dừng.

**Nguồn:** Tự biên soạn từ ba ý thầy bạn chép trong chat; không phải đề chính thức.

**Đã cho:**

~~~text
private static final BlockingQueue<Job> queue = new LinkedBlockingQueue<>();
private static final Map<String, Job> jobs = new ConcurrentHashMap<>();
private final String host;
private final int port;
public BO(String host, int port) { this.host = host; this.port = port; }

BO đã có submit/find theo hợp đồng; thiếu NGUYÊN run, chưa cho dòng nào bên trong method.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên method run, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void run() {
    while (!isInterrupted()) {
        try {
            Job job = queue.take();
            job.state = "RUNNING";
            try (Socket s = new Socket(host, port)) {
                s.setSoTimeout(240000);
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                dos.writeLong(job.input);
                dos.flush();
                job.result = Long.toString(dis.readLong());
                job.state = "DONE";
            } catch (Exception e) {
                job.result = "Worker loi";
                job.state = "FAILED";
            }
        } catch (InterruptedException e) { interrupt(); }
    }
}
~~~

- [ ] Có vòng while sống lâu và queue.take
- [ ] Mỗi Job một socket, TCP nằm trong run nền
- [ ] Gửi job.input long→flush→nhận long
- [ ] Lưu result trước DONE; lỗi thành FAILED ở bên trong vòng lặp
- [ ] InterruptedException khôi phục cờ để thoát; không tạo Thread lồng

Giống khung tài liệu: take→process→save. Ở đây process được viết đủ bằng TCP trong run, không giấu socket vào helper.

</details>

## 03. Worker: nguyên lớp TCP Server sống lâu

**Nhóm:** I. MVC–TCP Worker cơ bản · Mức2/3 · **Thiếu:** Nguyên file WorkerServer.java

Viết cả lớp: port mặc định6001 hoặc args[0], accept liên tục, mỗi connection một Thread, nhận long→Model→trả long.

**Nguồn:** Tự biên soạn từ ba ý thầy bạn chép trong chat; không phải đề chính thức.

**Đã cho:**

~~~text
Model.java đã có cùng source folder. Phải tự viết imports, lớp và main.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên file workerserver.java, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
// NGUON: Code on tap tu bien soan theo loi dan cua thay; khong phai code nguyen van.
import java.io.*;
import java.net.*;

public class WorkerServer {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 6001 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        s.setSoTimeout(10000);
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        dos.writeLong(Model.solve(dis.readLong()));
                        dos.flush();
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
~~~

- [ ] ServerSocket ngoài vòng accept
- [ ] accept ở main, mỗi s có Thread.start
- [ ] try(s), Model và stream trong handler
- [ ] catch từng client; main còn nhận việc

Handler kết thúc sau một việc là đúng. Tiến trình Worker còn sống nhờ vòng accept.

</details>

## 04. GET: tra trạng thái, không làm lại

**Nhóm:** I. MVC–TCP Worker cơ bản · Mức1/3 · **Thiếu:** Nguyên method doGet

Viết toàn doGet: tra id, không có404; đặt id/state/result và forward. Chống cache, dùng một snapshot state.

**Nguồn:** Tự biên soạn từ ba ý thầy bạn chép trong chat; không phải đề chính thức.

**Đã cho:**

~~~text
JobsServlet đã có BO chạy nền ở tầng app; gọi static BO.find. JSP nhận ba request attributes id/state/result.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên method doget, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    Job job = BO.find(req.getParameter("id"));
    if (job == null) { resp.sendError(404); return; }
    String state = job.state;
    resp.setHeader("Cache-Control", "no-store");
    req.setAttribute("id", job.id);
    req.setAttribute("state", state);
    req.setAttribute("result", state.equals("DONE") || state.equals("FAILED") ? job.result : "");
    req.getRequestDispatcher("/trang_thai.jsp").forward(req, resp);
}
~~~

- [ ] Chỉ find, không submit/solve
- [ ] null404 rồi return
- [ ] Snapshot state; terminal mới trả result
- [ ] request scope, no-store, forward đúng JSP

Giữ state vì dùng lại và tránh một phản hồi đọc lẫn các trạng thái.

</details>

## 05. View: nguyên JSP tự hỏi đến khi xong

**Nhóm:** I. MVC–TCP Worker cơ bản · Mức1/3 · **Thiếu:** Nguyên file trang_thai.jsp

Viết cả JSP hiển thị id/state/result; refresh1s khi chưa DONE/FAILED, thiếu state404.

**Nguồn:** Tự biên soạn từ ba ý thầy bạn chép trong chat; không phải đề chính thức.

**Đã cho:**

~~~text
Được forward từ GET /jobs?id=... sau PRG. id UUID và result số/lỗi cố định do server sinh.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên file trang_thai.jsp, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~jsp
<%@ page contentType="text/html; charset=UTF-8" %>
<%
String state = (String) request.getAttribute("state");
if (state == null) { response.sendError(404); return; }
%>
<!doctype html>
<html><head>
<% if (!state.equals("DONE") && !state.equals("FAILED")) { %>
<meta http-equiv="refresh" content="1">
<% } %>
</head><body>
<p>Ma viec: ${id}</p>
<p>Trang thai: ${state}</p>
<p>Ket qua: ${result}</p>
</body></html>
~~~

- [ ] state từ request, không application/biến khai báo JSP
- [ ] Chỉ refresh khi chưa DONE/FAILED
- [ ] Refresh GET hiện tại, không nộp POST lại
- [ ] View không BO/DAO/solve

PRG cho phép tải lại URL hiện tại rất ngắn mà giữ đúng id.

</details>

## 06. BO queue: xử lý ngay ở Web, không TCP

**Nhóm:** II. Biến thể theo đề · Mức2/3 · **Thiếu:** Nguyên method run, biến thể local

Model nằm trên Web chạy lâu, đề không bắt máy con. Viết trọn run lấy Job từ queue, chạy Model nền, lưu trạng thái; lỗi một việc không giết BO.

**Nguồn:** Chuyển ý tác vụ lâu ở câu hệ thống các đề2021/2023/2024/05-2025 thành bài luyện; không phải nguyên đề.

**Đã cho:**

~~~text
Đây là biến thể BO extends Thread chỉ có static queue/jobs và submit/find như bản chính. Đã start một lần. Không dùng host/port ở bài này; chỉ thay run mạng bằng run xử lý local.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên method run, biến thể local, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void run() {
    while (!isInterrupted()) {
        try {
            Job job = queue.take();
            job.state = "RUNNING";
            try {
                job.result = Long.toString(Model.solve(job.input));
                job.state = "DONE";
            } catch (InterruptedException e) {
                job.state = "FAILED";
                throw e;
            } catch (Exception e) { job.state = "FAILED"; }
        } catch (InterruptedException e) { interrupt(); }
    }
}
~~~

- [ ] queue.take trong vòng lặp
- [ ] Model.solve ở run nền, không Controller
- [ ] result trước DONE, lỗi FAILED
- [ ] InterruptedException không bị nuốt; dừng bằng interrupt

Chỉ khác bước xử lý: local gọi Model.solve; bản máy con gửi/nhận TCP. Cả hai đều giữ Controller trả sớm.

</details>

## 07. Đề chỉ khuyết module TCP Client

**Nhóm:** II. Biến thể theo đề · Mức2/3 · **Thiếu:** Nguyên method call

Viết cả call(long n): Worker localhost6001, connect3s/read4phút, gửi/nhận long, trả kết quả và tự đóng.

**Nguồn:** Tự soạn theo dạng khuyết module giao tiếp máy con.

**Đã cho:**

~~~text
call nằm trong TcpClient. Trong biến thể đề bài07, BO.run đã gọi call(job.input) và bắt IOException→FAILED. Chỉ viết module call; bản chính02 vẫn viết TCP trực tiếp.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng MVC đơn giản, Java17:
Job.java đã cho đầy đủ: id UUID final; input long final;
volatile String state="PENDING", result=""; constructor Job(long input).
Model.solve(long n) throws InterruptedException: xử lý lâu rồi trả long, nhận0..10^9.
BO extends Thread; static queue LinkedBlockingQueue<Job> và static jobs ConcurrentHashMap<String,Job>
dùng chung. Một BO(host,port) chạy nền cho mỗi máy Worker, start MỘT LẦN lúc bật app.
BO.submit(long n) tạo/lưu Job, queue.add rồi trả ngay; n sai ném IllegalArgumentException.
BO.find(String id) trả Job hoặc null, nhận được id=null.
BO.run: queue.take→TCP writeLong(job.input)→flush→readLong→lưu result/DONE.
TCP một job/một connection. Worker lỗi→FAILED; BO tiếp tục lấy job khác.
Servlet /jobs: POST redirect GET /jobs?id=...; GET forward /trang_thai.jsp,
đặt request attributes id/state/result. Không tạo BO mới trong mỗi POST.
Imports java.io.*, java.net.*, java.util.*, java.util.concurrent.*,
javax.servlet.*, javax.servlet.http.*. Nếu dùng Jakarta thì đổi hai import Servlet.
Demo một người dùng, RAM, queue chưa giới hạn, chưa owner/DB; không có cap100 hay round-robin.
Các bài độc lập; khuyết module nào viết trọn module đó.
~~~

</details>

**Ô khuyết:** viết nguyên method call, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public long call(long n) throws IOException {
    try (Socket s = new Socket()) {
        s.connect(new InetSocketAddress("localhost", 6001), 3000);
        s.setSoTimeout(240000);
        DataInputStream dis = new DataInputStream(s.getInputStream());
        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
        dos.writeLong(n);
        dos.flush();
        return dis.readLong();
    }
}
~~~

- [ ] Đủ socket/timeout/stream/try
- [ ] writeLong→flush→readLong
- [ ] IOException cho BO bắt
- [ ] Không Thread lồng khi caller đã nền

call đồng bộ đúng vì caller là thread nền. Không tự tách helper này vào bài02.

</details>

## 08. Xuly: UTF id/key, kiểm tra phản hồi

**Nhóm:** II. Biến thể theo đề · Mức3/3 · **Thiếu:** Nguyên method run

Viết cả run: RUNNING, gửi id/inputKey, nhận đúng id/key rồi DONE; sai id/key rỗng/mất kết nối→FAILED.

**Nguồn:** Tham khảo phần MVC bộ 5 đề luyện Word bạn cung cấp; các module mở rộng do tôi soạn, không phải đề thi thật.

**Đã cho:**

~~~text
Xuly có final id, inputKey, worker, dao như hợp đồng. BO gọi start(), không run() trực tiếp.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng UTF (biến thể luyện):
Web gửi writeUTF(id), writeUTF(inputKey), flush; Worker trả writeUTF(id),
writeUTF(resultKey), flush. Một connection/việc, chuỗi ngắn vừa writeUTF.
FileModel.solve(String inputKey) throws Exception đã cho, xử lý lâu, trả key không rỗng.
InputKey/resultKey trỏ kho chung mà cả hai máy đọc được, không mặc định là đường dẫn máy Web.
JobDAO đã cho: String create(int owner, String inputKey) throws SQLException
sinh UUID/lưu QUEUED; void update(String id, String state, String resultKey)
throws SQLException. DAO an toàn đa luồng, SQL nằm trong DAO.
Xuly extends Thread đã có constructor Xuly(String id, String inputKey,
InetSocketAddress worker, JobDAO dao), lưu các trường final cùng tên.
Java17, imports java.io.*, java.net.*, java.sql.*, java.util.*, java.util.concurrent.*.
Controller nộp rồi trả id; GET tra id+owner, View hỏi định kỳ.
~~~

</details>

**Ô khuyết:** viết nguyên method run, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void run() {
    try (Socket s = new Socket()) {
        dao.update(id, "RUNNING", null);
        s.connect(worker, 3000);
        s.setSoTimeout(180000);
        DataInputStream dis = new DataInputStream(s.getInputStream());
        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
        dos.writeUTF(id);
        dos.writeUTF(inputKey);
        dos.flush();
        if (!id.equals(dis.readUTF())) throw new IOException("Sai id");
        String resultKey = dis.readUTF();
        if (resultKey.isEmpty()) throw new IOException("Thieu ket qua");
        dao.update(id, "DONE", resultKey);
    } catch (Exception e) {
        try { dao.update(id, "FAILED", null); }
        catch (SQLException db) { System.out.println(db); }
    }
}
~~~

- [ ] Toàn bộ TCP/catch ở run, không Thread lồng
- [ ] UTF đúng thứ tự, flush
- [ ] Kiểm tra id/key trước DONE
- [ ] Lỗi FAILED; lỗi DB log

Không chép readLong của n² sang protocol chuỗi. DB hỏng thì không thể bảo đảm ghi FAILED, cần log.

</details>

## 09. Worker UTF: nguyên file máy con

**Nhóm:** II. Biến thể theo đề · Mức3/3 · **Thiếu:** Nguyên file UtfWorker.java

Viết cả lớp Worker6000 nhiều kết nối, nhận id/inputKey, FileModel.solve rồi trả id/resultKey. Lỗi một việc không giết Server.

**Nguồn:** Tham khảo phần MVC bộ 5 đề luyện Word bạn cung cấp; các module mở rộng do tôi soạn, không phải đề thi thật.

**Đã cho:**

~~~text
FileModel đã có. Đọc input timeout10s; solve không bị mốc này giới hạn.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng UTF (biến thể luyện):
Web gửi writeUTF(id), writeUTF(inputKey), flush; Worker trả writeUTF(id),
writeUTF(resultKey), flush. Một connection/việc, chuỗi ngắn vừa writeUTF.
FileModel.solve(String inputKey) throws Exception đã cho, xử lý lâu, trả key không rỗng.
InputKey/resultKey trỏ kho chung mà cả hai máy đọc được, không mặc định là đường dẫn máy Web.
JobDAO đã cho: String create(int owner, String inputKey) throws SQLException
sinh UUID/lưu QUEUED; void update(String id, String state, String resultKey)
throws SQLException. DAO an toàn đa luồng, SQL nằm trong DAO.
Xuly extends Thread đã có constructor Xuly(String id, String inputKey,
InetSocketAddress worker, JobDAO dao), lưu các trường final cùng tên.
Java17, imports java.io.*, java.net.*, java.sql.*, java.util.*, java.util.concurrent.*.
Controller nộp rồi trả id; GET tra id+owner, View hỏi định kỳ.
~~~

</details>

**Ô khuyết:** viết nguyên file utfworker.java, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
import java.io.*;
import java.net.*;

public class UtfWorker {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(6000)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        s.setSoTimeout(10000);
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        String id = dis.readUTF();
                        String resultKey = FileModel.solve(dis.readUTF());
                        dos.writeUTF(id);
                        dos.writeUTF(resultKey);
                        dos.flush();
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
~~~

- [ ] imports/main/ServerSocket/while accept
- [ ] Thread riêng, try(s)
- [ ] Đọc id trước key; trả id trước resultKey
- [ ] Handler lỗi, main còn sống

Giữ resultKey để chỉ gửi phản hồi thành công sau solve; lỗi đóng kết nối cho Xuly ghi FAILED.

</details>

## 10. BO.nop: QUEUED rồi start Xuly

**Nhóm:** II. Biến thể theo đề · Mức2/3 · **Thiếu:** Nguyên method nop

Viết nop(int owner, String inputKey) trả String id; tạo bản ghi trước, start Xuly rồi trả ngay.

**Nguồn:** Tham khảo phần MVC bộ 5 đề luyện Word bạn cung cấp; các module mở rộng do tôi soạn, không phải đề thi thật.

**Đã cho:**

~~~text
BO có final JobDAO dao và synchronized InetSocketAddress chonWorker() đã cho, danh sách không rỗng. Controller đã xác thực owner từ session, kiểm tra inputKey.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng UTF (biến thể luyện):
Web gửi writeUTF(id), writeUTF(inputKey), flush; Worker trả writeUTF(id),
writeUTF(resultKey), flush. Một connection/việc, chuỗi ngắn vừa writeUTF.
FileModel.solve(String inputKey) throws Exception đã cho, xử lý lâu, trả key không rỗng.
InputKey/resultKey trỏ kho chung mà cả hai máy đọc được, không mặc định là đường dẫn máy Web.
JobDAO đã cho: String create(int owner, String inputKey) throws SQLException
sinh UUID/lưu QUEUED; void update(String id, String state, String resultKey)
throws SQLException. DAO an toàn đa luồng, SQL nằm trong DAO.
Xuly extends Thread đã có constructor Xuly(String id, String inputKey,
InetSocketAddress worker, JobDAO dao), lưu các trường final cùng tên.
Java17, imports java.io.*, java.net.*, java.sql.*, java.util.*, java.util.concurrent.*.
Controller nộp rồi trả id; GET tra id+owner, View hỏi định kỳ.
~~~

</details>

**Ô khuyết:** viết nguyên method nop, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public String nop(int owner, String inputKey) throws SQLException {
    String id = dao.create(owner, inputKey);
    new Xuly(id, inputKey, chonWorker(), dao).start();
    return id;
}
~~~

- [ ] Đúng chữ ký/trả String
- [ ] Lưu trước start
- [ ] start không run/join
- [ ] Không chờ TCP trong request

Ngắn vì đề giao TCP cho module Xuly. Bài08 yêu cầu viết nguyên module đó.

</details>

## 11. Chọn Worker khi nhiều POST

**Nhóm:** II. Biến thể theo đề · Mức2/3 · **Thiếu:** Nguyên method chonWorker

Viết chonWorker() chọn luân phiên0,1,... quay về0, an toàn khi nhiều thread gọi.

**Nguồn:** Tham khảo phần MVC bộ 5 đề luyện Word bạn cung cấp; các module mở rộng do tôi soạn, không phải đề thi thật.

**Đã cho:**

~~~text
BO có final List<InetSocketAddress> workers bất biến/không rỗng; private int nextWorker=0.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng UTF (biến thể luyện):
Web gửi writeUTF(id), writeUTF(inputKey), flush; Worker trả writeUTF(id),
writeUTF(resultKey), flush. Một connection/việc, chuỗi ngắn vừa writeUTF.
FileModel.solve(String inputKey) throws Exception đã cho, xử lý lâu, trả key không rỗng.
InputKey/resultKey trỏ kho chung mà cả hai máy đọc được, không mặc định là đường dẫn máy Web.
JobDAO đã cho: String create(int owner, String inputKey) throws SQLException
sinh UUID/lưu QUEUED; void update(String id, String state, String resultKey)
throws SQLException. DAO an toàn đa luồng, SQL nằm trong DAO.
Xuly extends Thread đã có constructor Xuly(String id, String inputKey,
InetSocketAddress worker, JobDAO dao), lưu các trường final cùng tên.
Java17, imports java.io.*, java.net.*, java.sql.*, java.util.*, java.util.concurrent.*.
Controller nộp rồi trả id; GET tra id+owner, View hỏi định kỳ.
~~~

</details>

**Ô khuyết:** viết nguyên method chonworker, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public synchronized InetSocketAddress chonWorker() {
    InetSocketAddress worker = workers.get(nextWorker);
    nextWorker = (nextWorker + 1) % workers.size();
    return worker;
}
~~~

- [ ] Khóa cả lấy và đổi chỉ số
- [ ] Chỉ số trong miền
- [ ] Không xử lý/TCP khi giữ khóa
- [ ] Trả một endpoint

Luân phiên không đồng nghĩa ít tải nhất hay tự failover.

</details>

## 12. 50 POST: giới hạn2 việc, queue10

**Nhóm:** II. Biến thể theo đề · Mức3/3 · **Thiếu:** Nguyên method nop dùng pool

Viết nop tạo QUEUED rồi nộp Xuly vào pool. Đầy ghi REJECTED và ném lỗi để Controller503; không Thread ngoài pool.

**Nguồn:** Tham khảo phần MVC bộ 5 đề luyện Word bạn cung cấp; các module mở rộng do tôi soạn, không phải đề thi thật.

**Đã cho:**

~~~text
BO có dao/chonWorker như bài10. Pool đã khởi tạo một lần:
final ExecutorService pool = new ThreadPoolExecutor(2, 2, 0L, TimeUnit.MILLISECONDS,
    new ArrayBlockingQueue<>(10), new ThreadPoolExecutor.AbortPolicy());
Xuly extends Thread vẫn là Runnable: pool.execute(new Xuly(...)) hợp lệ.
Controller bắt RejectedExecutionException→503, SQLException→500.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng UTF (biến thể luyện):
Web gửi writeUTF(id), writeUTF(inputKey), flush; Worker trả writeUTF(id),
writeUTF(resultKey), flush. Một connection/việc, chuỗi ngắn vừa writeUTF.
FileModel.solve(String inputKey) throws Exception đã cho, xử lý lâu, trả key không rỗng.
InputKey/resultKey trỏ kho chung mà cả hai máy đọc được, không mặc định là đường dẫn máy Web.
JobDAO đã cho: String create(int owner, String inputKey) throws SQLException
sinh UUID/lưu QUEUED; void update(String id, String state, String resultKey)
throws SQLException. DAO an toàn đa luồng, SQL nằm trong DAO.
Xuly extends Thread đã có constructor Xuly(String id, String inputKey,
InetSocketAddress worker, JobDAO dao), lưu các trường final cùng tên.
Java17, imports java.io.*, java.net.*, java.sql.*, java.util.*, java.util.concurrent.*.
Controller nộp rồi trả id; GET tra id+owner, View hỏi định kỳ.
~~~

</details>

**Ô khuyết:** viết nguyên method nop dùng pool, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public String nop(int owner, String inputKey) throws SQLException {
    String id = dao.create(owner, inputKey);
    try {
        pool.execute(new Xuly(id, inputKey, chonWorker(), dao));
    } catch (RejectedExecutionException e) {
        dao.update(id, "REJECTED", null);
        throw e;
    }
    return id;
}
~~~

- [ ] execute pool, không start Xuly
- [ ] Đầy không chặn; ghi REJECTED
- [ ] Ném lỗi lại cho Controller
- [ ] Không CallerRunsPolicy chạy tác vụ ở HTTP

Executor gọi run trên thread pool. Nếu DB ghi REJECTED cũng lỗi thì SQLException→500 theo hợp đồng.

</details>

## 13. BO: tên file upload không đè nhau

**Nhóm:** III. PDF: queue, upload và DAO · Mức1/3 · **Thiếu:** Nguyên method buildInputPath

Viết cả buildInputPath giữ chữ ký gốc có originalFileName, nhưng đặt file theo userId_UUID.pdf; không dùng tên gốc/timestamp.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
ConvertBO có private static final String UPLOAD_DIR = "D:/pdf_app/uploads/"; userId/jobId do server sinh, không nhận jobId từ form.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method buildinputpath, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public String buildInputPath(int userId, String jobId, String originalFileName) {
    return UPLOAD_DIR + userId + "_" + jobId + ".pdf";
}
~~~

- [ ] Giữ nguyên chữ ký đề
- [ ] userId+UUID tạo đường dẫn riêng
- [ ] Không originalFileName/timestamp/SDF dùng chung
- [ ] Không lưu vào biến instance mutable

Không xóa tham số đề cho chỉ vì không dùng. Hai tab nộp hai UUID khác nhau.

</details>

## 14. BO: tên file kết quả riêng từng job

**Nhóm:** III. PDF: queue, upload và DAO · Mức1/3 · **Thiếu:** Nguyên method buildOutputPath

Viết buildOutputPath tạo userId_UUID.docx, bảo đảm hai người/hai tab không ghi đè.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
ConvertBO có private static final String OUTPUT_DIR = "D:/pdf_app/outputs/";
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method buildoutputpath, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public String buildOutputPath(int userId, String jobId) {
    return OUTPUT_DIR + userId + "_" + jobId + ".docx";
}
~~~

- [ ] Đúng chữ ký
- [ ] Cả userId và jobId trong tên
- [ ] Đuôi docx
- [ ] Không result.docx cố định/biến dùng chung

Input/output cùng stem của một job, không phải một file chung cho mọi người.

</details>

## 15. BO: chạy tác vụ không lẫn dữ liệu

**Nhóm:** III. PDF: queue, upload và DAO · Mức2/3 · **Thiếu:** Nguyên method processTask

Viết processTask: PROCESSING→gọi hàm chuyển đổi đã cho→DONE; dùng trực tiếp DTO của việc hiện tại, không biến instance currentInputPath.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
Đã có jobDAO, simulateHeavyConvert như hợp đồng. Worker ở bài18 chịu trách nhiệm FAILED nếu method ném lỗi.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method processtask, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void processTask(ConvertTask task) throws Exception {
    jobDAO.updateStatus(task.jobId(), "PROCESSING", null);
    simulateHeavyConvert(task.inputPath(), task.outputPath());
    jobDAO.updateStatus(task.jobId(), "DONE", null);
}
~~~

- [ ] PROCESSING trước tác vụ
- [ ] Dùng task hiện tại, không field mutable
- [ ] DONE chỉ sau thành công
- [ ] Ném lỗi cho Worker xử lý FAILED

Không catch rồi vẫn DONE. Hàm gốc chỉ giả lập, không được coi là bộ chuyển PDF thật.

</details>

## 16. Listener: khởi tạo queue50 và3 Worker

**Nhóm:** III. PDF: queue, upload và DAO · Mức2/3 · **Thiếu:** Nguyên method contextInitialized

Điền nguyên contextInitialized: queue50, BO/DAO dùng DS, lưu hai key đúng hợp đồng, khởi động đúng3 Worker sống lâu.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
AppQueueListener implements ServletContextListener đã có:
private ExecutorService workerPool;
private volatile boolean running;
Inner class ConvertWorker implements Runnable có các trường final
BlockingQueue<ConvertTask> queue, ConvertBO convertBO; constructor gán hai trường đó.
ConvertWorker là lớp inner không static để đọc running của Listener.
AppQueueListener gắn @WebListener. DS đã tồn tại trong ServletContext.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method contextinitialized, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void contextInitialized(ServletContextEvent sce) {
    ServletContext ctx = sce.getServletContext();
    BlockingQueue<ConvertTask> queue = new ArrayBlockingQueue<>(50);
    ConvertBO bo = new ConvertBO(new JobDAO((DataSource) ctx.getAttribute("DS")));
    ctx.setAttribute("PDF_QUEUE", queue);
    ctx.setAttribute("CONVERT_BO", bo);
    running = true;
    workerPool = Executors.newFixedThreadPool(3);
    for (int i = 0; i < 3; i++)
        workerPool.execute(new ConvertWorker(queue, bo));
}
~~~

- [ ] queue dung lượng50
- [ ] Đúng DS/PDF_QUEUE/CONVERT_BO
- [ ] running=true trước submit Worker
- [ ] pool3, chỉ tạo3 Worker chờ take

Khởi tạo lúc bật Web, không tạo3 Worker mới trong mỗi POST.

</details>

## 17. Listener: dừng Worker khi redeploy

**Nhóm:** III. PDF: queue, upload và DAO · Mức2/3 · **Thiếu:** Nguyên method contextDestroyed

Điền cả contextDestroyed để Worker ngừng, kể cả đang bị chặn ở queue.take().

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
AppQueueListener implements ServletContextListener đã có:
private ExecutorService workerPool;
private volatile boolean running;
Inner class ConvertWorker implements Runnable có các trường final
BlockingQueue<ConvertTask> queue, ConvertBO convertBO; constructor gán hai trường đó.
ConvertWorker là lớp inner không static để đọc running của Listener.
AppQueueListener gắn @WebListener. DS đã tồn tại trong ServletContext.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method contextdestroyed, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void contextDestroyed(ServletContextEvent sce) {
    running = false;
    if (workerPool != null) workerPool.shutdownNow();
}
~~~

- [ ] volatile running=false
- [ ] Kiểm tra pool khác null
- [ ] shutdownNow gửi interrupt cho take/sleep
- [ ] Worker.run phải xử lý InterruptedException như bài18

Shutdown là hợp tác: take/sleep đáp ứng interrupt, hàm tính toán thực tế cũng phải hỗ trợ ngắt nếu muốn dừng sớm.

</details>

## 18. Worker: file lỗi vẫn tiếp tục lấy việc

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method run

Viết nguyên run: queue.take trong vòng lặp; tác vụ lỗi ghi FAILED rồi tiếp tục; interrupt khôi phục cờ và thoát. Không để lỗi một file giết Worker.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
AppQueueListener implements ServletContextListener đã có:
private ExecutorService workerPool;
private volatile boolean running;
Inner class ConvertWorker implements Runnable có các trường final
BlockingQueue<ConvertTask> queue, ConvertBO convertBO; constructor gán hai trường đó.
ConvertWorker là lớp inner không static để đọc running của Listener.
AppQueueListener gắn @WebListener. DS đã tồn tại trong ServletContext.
processTask có thể ném InterruptedException hoặc lỗi khác; markFailed có thể SQLException. Hỏng DB khi ghi FAILED thì log rồi vẫn tiếp tục.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method run, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void run() {
    while (running && !Thread.currentThread().isInterrupted()) {
        try {
            ConvertTask task = queue.take();
            try {
                convertBO.processTask(task);
            } catch (InterruptedException e) { throw e; }
              catch (Exception e) {
                try { convertBO.markFailed(task.jobId(), "Chuyen doi loi"); }
                catch (SQLException db) { System.out.println(db); }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
    }
}
~~~

- [ ] take trong while, không busy loop
- [ ] catch lỗi từng việc ở bên trong vòng lặp
- [ ] FAILED gắn đúng task.jobId, lỗi DB log
- [ ] InterruptedException tách trước Exception
- [ ] Khôi phục interrupt và break

Không thể bỏ các catch cần thiết mà vẫn giữ đúng đề. Queue RAM không bền: redeploy có thể mất việc/chừa PROCESSING; phục hồi không nằm trong module này.

</details>

## 19. POST upload: lưu file, offer rồi PRG

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method doPost

Viết cả doPost: kiểm tra login, lấy pdfFile, lưu file UUID trước khi trả HTTP; BO lưu PENDING; queue.offer, đầy REJECTED+503; thành công redirect status.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
SubmitConvertServlet extends HttpServlet đã có @WebServlet("/convert"),
@MultipartConfig(maxFileSize = 20L * 1024 * 1024).
Part tên "pdfFile"; session không có userId thì redirect /login.jsp.
pdfFile thiếu/rỗng400; quá giới hạn multipart413; SQLException500.
Danh tính từ session, không từ tham số owner. Không có trường riêng lưu job/req.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method dopost, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
        return;
    }
    try {
        int userId = (Integer) session.getAttribute("userId");
        ConvertBO bo = (ConvertBO) getServletContext().getAttribute("CONVERT_BO");
        BlockingQueue<ConvertTask> queue =
            (BlockingQueue<ConvertTask>) getServletContext().getAttribute("PDF_QUEUE");
        Part pdf = req.getPart("pdfFile");
        if (pdf == null || pdf.getSize() == 0) { resp.sendError(400); return; }
        String id = UUID.randomUUID().toString();
        ConvertTask task = new ConvertTask(id, userId,
            bo.buildInputPath(userId, id, pdf.getSubmittedFileName()),
            bo.buildOutputPath(userId, id));
        pdf.write(task.inputPath());
        bo.createPendingJob(task);
        if (!queue.offer(task)) {
            bo.markRejected(id, "Hang doi day");
            resp.sendError(503);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/job-status?jobId=" + id);
    } catch (IllegalStateException e) { resp.sendError(413); }
      catch (SQLException e) { resp.sendError(500); }
}
~~~

- [ ] Login guard, userId từ session
- [ ] File lưu xong trước enqueue; DTO không req/Part
- [ ] BO tạo PENDING trước queue.offer
- [ ] offer không put, full REJECTED+503+return
- [ ] PRG giữ đúng jobId; không solve/join
- [ ] Không lưu dữ liệu từng request vào field/ServletContext

Đây là module dài nhất vì đề yêu cầu trọn upload+login+queue+lỗi. HTTP vẫn phải nhận/lưu upload và ghi DB ngắn; chỉ phần chuyển đổi lâu được tách nền.

</details>

## 20. GET: chỉ chủ sở hữu xem được

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method doGet

Viết cả doGet /job-status: xác thực, BO tra id+userId; không thấy/không thuộc chủ403; request scope→JSP, không làm lại việc.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
JobStatusServlet extends HttpServlet không có field currentJob. JSP nhận request attribute job kiểu model.JobBean. Theo đề này null trả403, SQLException500.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method doget, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
        return;
    }
    try {
        ConvertBO bo = (ConvertBO) getServletContext().getAttribute("CONVERT_BO");
        JobBean job = bo.getOwnedJob(req.getParameter("jobId"),
            (Integer) session.getAttribute("userId"));
        if (job == null) { resp.sendError(403); return; }
        resp.setHeader("Cache-Control", "no-store");
        req.setAttribute("job", job);
        req.getRequestDispatcher("/job_status.jsp").forward(req, resp);
    } catch (SQLException e) { resp.sendError(500); }
}
~~~

- [ ] Session false, không tin userId từ form
- [ ] Tra cả id và owner qua BO
- [ ] Job cục bộ, req.setAttribute
- [ ] Không application scope/currentJob field
- [ ] GET không enqueue/processTask

UUID khó đoán vẫn chưa đủ: phải kiểm tra chủ sở hữu ở truy vấn DB.

</details>

## 21. PDF View: nguyên JSP dừng đúng trạng thái

**Nhóm:** III. PDF: queue, upload và DAO · Mức2/3 · **Thiếu:** Nguyên file job_status.jsp

Viết toàn JSP: request job, thiếu403, hiện id/status; chỉ refresh5s khi PENDING/PROCESSING, không dùng biến dùng chung.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
GET có kiểm tra owner đã forward request attribute job. JobId UUID và status hằng server sinh. Không yêu cầu in đường dẫn file/lỗi người dùng hoặc triển khai download.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên file job_status.jsp, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~jsp
<%@ page contentType="text/html; charset=UTF-8" import="model.JobBean" %>
<%
JobBean job = (JobBean) request.getAttribute("job");
if (job == null) { response.sendError(403); return; }
String status = job.getStatus();
%>
<!doctype html>
<html><head>
<% if ("PENDING".equals(status) || "PROCESSING".equals(status)) { %>
<meta http-equiv="refresh" content="5">
<% } %>
</head><body>
<p>Ma viec: <%= job.getJobId() %></p>
<p>Trang thai: <%= status %></p>
</body></html>
~~~

- [ ] Job local trong <% %, không <%!
- [ ] Đọc request, không application
- [ ] PENDING/PROCESSING mới refresh
- [ ] DONE/FAILED/REJECTED đều dừng
- [ ] View không DAO/BO/solve

Servlet dùng lại một instance cho nhiều người: JSP declaration/Servlet field không phải chỗ chứa job hiện tại.

</details>

## 22. DAO: tìm đúng id và chủ sở hữu

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method findJobByIdAndUser

Viết trọn truy vấn prepared statement lọc job_id và user_id, trả JobBean hoặc null, đóng Connection/PS/RS kể cả lỗi.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
JobDAO đã sửa chỉ giữ final DataSource dataSource, constructor gán DS không mở conn. Không có Connection field dùng chung.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method findjobbyidanduser, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public JobBean findJobByIdAndUser(String jobId, int sessionUserId)
        throws SQLException {
    String sql = "SELECT job_id,user_id,input_path,output_path,status,error_msg "
        + "FROM jobs WHERE job_id=? AND user_id=?";
    try (Connection conn = dataSource.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, jobId);
        ps.setInt(2, sessionUserId);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            JobBean job = new JobBean(rs.getString("job_id"), rs.getInt("user_id"),
                rs.getString("input_path"), rs.getString("output_path"),
                rs.getString("status"));
            job.setErrorMessage(rs.getString("error_msg"));
            return job;
        }
    }
}
~~~

- [ ] WHERE cả id AND userId
- [ ] Bind đủ hai tham số
- [ ] Mỗi call Connection cục bộ
- [ ] try resources cả conn/ps/rs
- [ ] Map đúng JobBean, không có null

Khóa synchronized DAO không thay được kiểm tra owner; lấy Connection riêng từ pool cho mỗi lần gọi.

</details>

## 23. DAO: INSERT PENDING an toàn đa luồng

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method insertPending

Viết nguyên insertPending(JobBean job), dùng Connection riêng và prepared statement, đóng resources tự động.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
BO đã tạo JobBean status PENDING. JobDAO chỉ có final DataSource dataSource, không Connection field.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method insertpending, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void insertPending(JobBean job) throws SQLException {
    String sql = "INSERT INTO jobs(job_id,user_id,input_path,output_path,status) "
        + "VALUES(?,?,?,?,?)";
    try (Connection conn = dataSource.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, job.getJobId());
        ps.setInt(2, job.getUserId());
        ps.setString(3, job.getInputPath());
        ps.setString(4, job.getOutputPath());
        ps.setString(5, job.getStatus());
        ps.executeUpdate();
    }
}
~~~

- [ ] Connection cục bộ từ DS
- [ ] 5 cột/5 bind đúng thứ tự
- [ ] executeUpdate không executeQuery
- [ ] SQLexception truyền BO/Controller, resources tự đóng

Không rút gọn bằng nối chuỗi SQL hay dùng chung một Connection.

</details>

## 24. DAO: cập nhật đúng job, không nhầm dữ liệu

**Nhóm:** III. PDF: queue, upload và DAO · Mức3/3 · **Thiếu:** Nguyên method updateStatus

Viết cả updateStatus(jobId,status,errorMsg), chỉ sửa đúng job_id, prepared statement và Connection riêng.

**Nguồn:** Tham khảo ThucHanh_Code_DeTrong/DE_BAI.md và các file tương ứng; lời giải/module khuyết do tôi soạn.

**Đã cho:**

~~~text
Chỉ Worker/BO nội bộ gọi updateStatus; HTTP không cho người dùng cập nhật job bất kỳ. errorMsg có thể null.
~~~

<details>
<summary>Hợp đồng/kiểu dữ liệu/imports</summary>


~~~text
Hợp đồng PDF (theo ThucHanh_Code_DeTrong, Java17/Tomcat10+):
Imports java.io.*, java.sql.*, java.util.*, java.util.concurrent.*, javax.sql.DataSource;
jakarta.servlet.*, jakarta.servlet.http.*, jakarta.servlet.annotation.*;
model.ConvertTask, model.JobBean, bo.ConvertBO, dao.JobDAO. Không đổi javax.sql thành jakarta.sql.
DTO bất biến đã cho: package model; public record ConvertTask(String jobId, int userId,
String inputPath, String outputPath) {}. Không giữ request/session/Part trong DTO.
JobBean đã cho constructor JobBean(String jobId,int userId,String inputPath,
String outputPath,String status); getter getJobId/getUserId/getInputPath/getOutputPath/
getStatus/getErrorMessage và setter setErrorMessage(String). Getter kiểu tương ứng.
ConvertBO giữ final JobDAO jobDAO; không currentInputPath/SDF hay dữ liệu từng người.
Đã có buildInputPath(int userId,String jobId,String originalFileName),
buildOutputPath(int userId,String jobId), createPendingJob(ConvertTask),
markRejected(String jobId,String reason), markFailed(String jobId,String reason),
getOwnedJob(String jobId,int userId). Các hàm DB throws SQLException;
getOwnedJob gọi DAO lọc cả id+owner, trả null nếu không thấy/không thuộc chủ.
processTask(ConvertTask) throws Exception. simulateHeavyConvert(String input,String output)
throws InterruptedException đã cho, giả lập10s; PDF hỏng ném RuntimeException.
JobDAO chỉ giữ final DataSource dataSource; constructor JobDAO(DataSource) không mở Connection,
không throws SQLException. Đã sửa constructor/field cũ của bộ đề trước khi luyện method DAO.
DAO có insertPending(JobBean), updateStatus(String id,String status,String errorMsg),
findJobByIdAndUser(String id,int userId); các hàm throws SQLException.
ServletContext chứa DS (DataSource đã cấu hình), PDF_QUEUE (BlockingQueue<ConvertTask>),
CONVERT_BO (ConvertBO dùng chung). Listener tạo queue50, đúng3 Worker lúc bật app.
Session "userId" là Integer được login đặt. Bảng jobs:
job_id(PK),user_id,input_path,output_path,status,error_msg.
Các thư mục D:/pdf_app/uploads/ và D:/pdf_app/outputs/ đã tồn tại, ghi được.
JobId là UUID do server sinh; userId từ session. Trạng thái:
PENDING→PROCESSING→DONE hoặc FAILED; queue đầy→REJECTED.
POST /convert→redirect GET /job-status?jobId=...→forward /job_status.jsp.
Worker ở đây là thread nội bộ Web, không phải tiến trình TCP ở máy con.
Trong từng bài, module đang hỏi là phần duy nhất bị thiếu; các API khác ở trên đã cho.
~~~

</details>

**Ô khuyết:** viết nguyên method updatestatus, gồm chữ ký và toàn thân/module.


~~~text
// VIET NGUYEN MODULE TAI DAY
~~~

<details>
<summary>Đáp án nguyên module và tự kiểm</summary>


~~~java
public void updateStatus(String jobId, String status, String errorMsg)
        throws SQLException {
    String sql = "UPDATE jobs SET status=?,error_msg=? WHERE job_id=?";
    try (Connection conn = dataSource.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, status);
        ps.setString(2, errorMsg);
        ps.setString(3, jobId);
        ps.executeUpdate();
    }
}
~~~

- [ ] WHERE job_id, không update toàn bảng
- [ ] Bind status/error/id đúng thứ tự
- [ ] Connection local, tự đóng
- [ ] Lỗi truyền caller, không giả DONE

Bảo vệ đọc theo owner ở bài22; cập nhật này là API nội bộ cho BO/Worker, không phải endpoint người dùng.

</details>
