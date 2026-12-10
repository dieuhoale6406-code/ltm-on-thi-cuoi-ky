# MVC dễ thuộc: BO lấy việc từ queue rồi gọi TCP Worker

**Bản chính đã sửa source thật**, không chỉ thay lời giải thích. Bỏ cap100 và bộ chọn Worker luân phiên; BO extends Thread chạy nền từ lúc bật app. Job ở đây tương ứng Task trong tài liệu.

Tham khảo mục5/Bài8 của [tài liệu bạn gửi](https://docs.google.com/document/d/10QwtqPrYEiVPdWRRfFoLEU92W5gNnV3vAV3yZgqPITI/edit). Code dưới do tôi biên soạn; TCP/Job/View được cài đủ, không giả định process/saveResult chưa khai báo.

## Chỉ nhớ ba việc

~~~text
Controller: BO.submit(n) → trả/redirect ngay
BO.run:     queue.take → gửi TCP → nhận → lưu result/DONE (lỗi FAILED)
View:       GET id định kỳ → BO.find → chưa xong hỏi lại, xong dừng
~~~

Khởi động BO **một lần**, trước khi nhận request:
~~~java
new BO("localhost", 6001).start();
~~~

Đây là lệnh khởi tạo app, không đặt trong doPost. WebMain.java thật đã làm việc này. Nếu có máy Worker2, start thêm BO(host2,port2) một lần; chúng dùng chung queue, BO rảnh lấy job tiếp. Không cần nextWorker hay thuật toán luân phiên.

## 1. Job.java — dữ liệu đã khai báo rõ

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

Mỗi request tạo Job mới, không dùng một result chung. Map tra theo UUID; volatile công bố state/result giữa BO và HTTP. Không cần thuộc cách sinh UUID nếu đề đã cho id.

## 2. BO.java — nguyên lớp, không helper giấu phần mạng

submit chỉ lưu và enqueue, không chờ xử lý. run mới là phần dài cần viết khi đề hỏi module BO xử lý nền.

~~~java
// NGUON: Code on tap tu bien soan theo khung BO Thread/queue; khong phai nguyen van thay.
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO extends Thread {
    private static final BlockingQueue<Job> queue = new LinkedBlockingQueue<>();
    private static final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final String host;
    private final int port;
    public BO(String host, int port) { this.host = host; this.port = port; }

    public static Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L) throw new IllegalArgumentException();
        Job job = new Job(n);
        jobs.put(job.id, job);
        queue.add(job);
        return job;
    }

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

    public static Job find(String id) {
        return id == null ? null : jobs.get(id);
    }
}
~~~

Đọc run theo đúng thứ tự: take → RUNNING → Socket → dis/dos → gửi → nhận → DONE. catch lỗi từng job nằm trong vòng lặp nên một việc lỗi không giết BO. interrupt lúc đang take làm BO thoát; không tự hủy Socket đang chờ I/O.

LinkedBlockingQueue không đặt capacity giống khung tài liệu, nên add không chờ chỗ trống; **chưa quản lý quá tải**. Nếu đề bắt bounded queue, offer/503 hoặc listener/shutdown thì học module tương ứng, không coi bản này là đã có.

## 3. WorkerServer.java — máy con luôn accept tiếp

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

Worker độc lập là tiến trình ở máy con. Thread handler xong một job đóng socket, main vẫn accept. Chụp/n²/chuyển PDF là nghiệp vụ khác nhau; ở đây Model.solve được khai báo ngay dưới.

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

## 4. Hai module Controller Servlet

Đề cho JobsServlet extends HttpServlet, mapping /jobs, và BO đã start một lần lúc app khởi tạo. Imports java.io.*, javax.servlet.*, javax.servlet.http.*; project Jakarta thay hai import Servlet tương ứng. Các method này để viết giấy, không dán vào Controller implements HttpHandler của bản JDK.

**POST nguyên hàm:**

~~~java
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
    try {
        Job job = BO.submit(Long.parseLong(req.getParameter("n")));
        resp.sendRedirect(req.getContextPath() + "/jobs?id=" + job.id);
    } catch (IllegalArgumentException e) { resp.sendError(400); }
}
~~~

**GET nguyên hàm:**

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

POST chỉ nộp, GET chỉ tra. Không join, không queue.take, không đọc TCP trong Controller. Giữ snapshot state khi dựng một phản hồi.

## 5. trang_thai.jsp — View tự hỏi lại

Được forward từ GET /jobs?id=... sau redirect PRG; không import Job vì GET đã đặt id/state/result.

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

Refresh URL GET hiện tại giữ đúng id, không gửi lại POST. DONE/FAILED không sinh meta refresh. Nội dung demo là UUID/trạng thái/kết quả số hoặc thông báo lỗi cố định; dữ liệu người dùng ở bài khác cần escape HTML.

## 6. Đối chiếu ba ý thầy

| Ý thầy | Chỗ đáp ứng |
|---|---|
| Worker làm xong vẫn sống | WorkerServer while accept tiếp; handler chỉ đóng socket của job |
| Tác vụ nặng luồng riêng, trả View sớm | BO đã start; submit enqueue rồi return, POST redirect ngay |
| View định kỳ xem xong chưa | GET chỉ find; JSP hỏi1s, dừng DONE/FAILED |

~~~text
Browser --HTTP--> Web: Controller + View + BO Thread + queue/jobs RAM
                                  |
                                  +--TCP--> Máy Worker: WorkerServer + Model
~~~

Không giữ HTTP chờ vài phút nữa. TCP BO chờ đọc tối đa4phút mỗi lần; connect dùng timeout mặc định của hệ điều hành, xảy ra ở BO nền. Worker chờ input10s không giới hạn solve. Không hứa mọi timeout biến mất.

**Đề đổi:** long→long giữ protocol; UTF id/key thì đổi đúng cả hai đầu. Đề cho Task/DAO/process/saveResult thì dùng chữ ký đó, không tự chép Job n². Bắt owner/DB/giới hạn queue thì thêm đúng module. Một job ở đây do một Worker xử lý; nếu đề bắt chia một job ra nhiều phần và tổng hợp, cần module chia/ghép riêng.

Map/queue RAM mất khi Web tắt; demo chưa owner, DB, retry hay khôi phục việc. Mọi con số/UUID/n² là lựa chọn minh họa của tôi.

**Luyện:** [24 bài khuyết nguyên module](../luyen-dien-module.html), ưu tiên01–05. Bài02 hiện yêu cầu nguyên BO.run, không điền vài dòng trong khung.

Chỉ đọc/sửa source, không chạy hoặc biên dịch Java.
