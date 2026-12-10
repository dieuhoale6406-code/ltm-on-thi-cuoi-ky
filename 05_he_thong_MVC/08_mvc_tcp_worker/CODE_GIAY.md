# MVC–TCP Worker: bản đầy đủ, viết nguyên module

**Đã rút gọn cả module.** Thread, socket và bắt lỗi vẫn nằm trong hàm cần học. Mở [24 đề khuyết nguyên module](../luyen-dien-module.html), hoặc [bản in kèm đáp án](../DE_KHUYET_MODULE.md).

Code do tôi biên soạn theo ba ý thầy. n², UUID, Map và các con số là ví dụ tự chọn, không phải source nguyên văn của thầy. Không có một mã nguồn áp dụng nguyên xi cho mọi đề.

## 1. Luồng phải thuộc

~~~text
Browser POST n → Controller → BO.submit
                              tạo Job → start Thread → return Job ngay
Browser ← redirect /jobs?id=... ← Controller
Browser GET /jobs?id=... → Controller → BO.find → View

Thread BO → TCP gửi n → Worker độc lập → Model.solve
          ← TCP kết quả ←
          lưu result rồi DONE; lỗi → FAILED

View: còn PENDING/RUNNING → 1 giây GET lại; DONE/FAILED → dừng.
~~~

Redirect thêm một GET ngắn để hiện View, không đợi solve. Đây là PRG: POST → Redirect → GET. Không gọi join(), solve() hay chờ TCP trong Controller. Worker và thread BO là hai thành phần khác nhau.

## 2. Job.java và Model.java

Job là lớp tự khai báo dưới đây, không có sẵn trong Java. Mỗi public class ở file riêng, cùng source folder. Nếu IDE chưa nhận Job, mở MVC-Worker.code-workspace. Ví dụ một người dùng, chưa có owner/DB.
~~~java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.util.UUID;

// Model dữ liệu: mỗi yêu cầu có trạng thái và kết quả riêng.
public class Job {
    public final String id = UUID.randomUUID().toString();
    public final long input;
    public final String worker;
    public volatile String state = "PENDING";
    public volatile String result = "";

    public Job(long input, String worker) {
        this.input = input;
        this.worker = worker;
    }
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

## 3. BO.java — nguyên lớp điều phối

Đã bỏ bộ đếm running, khóa giảm biến và rollback start để giảm phần phụ. Chọn worker luân phiên và tối đa100 bản ghi RAM là phần minh họa; **không phải giới hạn số thread hay hàng đợi**. Kho đầy thì503, demo chưa xóa job cũ. Nếu đề bắt queue, học nhóm III của bộ24 bài.

~~~java
// NGUON: Code on tap tu bien soan theo loi dan cua thay; khong phai code nguyen van.
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private int nextWorker;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty()) throw new IllegalArgumentException();
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L) throw new IllegalArgumentException();
        if (jobs.size() >= 100) throw new RejectedExecutionException();
        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size();
        Job job = new Job(n, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);
        new Thread(() -> {
            job.state = "RUNNING";
            try (Socket s = new Socket()) {
                s.connect(worker, 3000);
                s.setSoTimeout(240000);
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                dos.writeLong(n);
                dos.flush();
                job.result = Long.toString(dis.readLong());
                job.state = "DONE";
            } catch (Exception e) {
                job.result = "Worker loi";
                job.state = "FAILED";
            }
        }).start();
        return job;
    }

    public Job find(String id) {
        return id == null ? null : jobs.get(id);
    }
}
~~~

Ghi result trước DONE/FAILED. GET đọc một lần state rồi mới đọc result khi kết thúc; volatile giúp các thread nhìn thấy cập nhật. synchronized chỉ bảo vệ nộp/chọn worker ngắn; Thread mới không giữ khóa đó trong lúc solve.

## 4. WorkerServer.java — nguyên lớp TCP Server độc lập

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

Main ở máy Worker luôn accept tiếp. Xong một việc chỉ đóng socket s và kết thúc thread phục vụ việc đó. Không đóng ServerSocket sau mỗi POST, không System.exit().

## 5. Controller — hai module Servlet đầy đủ

Đề cho lớp JobsServlet extends HttpServlet, mapping /jobs, trường BO bo khởi tạo một lần. Imports: java.io.*, java.util.concurrent.RejectedExecutionException, javax.servlet.*, javax.servlet.http.*. Nếu đề dùng Jakarta thì đổi hai import Servlet sang jakarta.servlet, không trộn.

Đây là Servlet học giấy. Controller.java thật trong thư mục là adapter JDK HTTP; không dán hai method này vào lớp implements HttpHandler.

**Module doPost:** nộp một lần rồi redirect. parseLong/BO nhận lỗi số400; kho đầy503.

~~~java
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
    try {
        Job job = bo.submit(Long.parseLong(req.getParameter("n")));
        resp.sendRedirect(req.getContextPath() + "/jobs?id=" + job.id);
    } catch (RejectedExecutionException e) { resp.sendError(503); }
      catch (IllegalArgumentException e) { resp.sendError(400); }
}
~~~

**Module doGet:** chỉ tra cứu rồi forward, không nộp lại.

~~~java
protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    Job job = bo.find(req.getParameter("id"));
    if (job == null) { resp.sendError(404); return; }
    String state = job.state;
    resp.setHeader("Cache-Control", "no-store");
    req.setAttribute("id", job.id);
    req.setAttribute("state", state);
    req.setAttribute("result", state.equals("DONE") || state.equals("FAILED") ? job.result : "");
    req.getRequestDispatcher("/trang_thai.jsp").forward(req, resp);
}
~~~

## 6. trang_thai.jsp — nguyên file View

Được forward từ GET /jobs?id=...; id/state/result đã đặt vào request. Không cần import Job trong JSP.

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

content="1" tải lại **URL GET hiện tại**, giữ nguyên id. Cách ngắn này dựa vào PRG; nếu đổi sang forward trực tiếp từ POST phải chỉ rõ URL GET để tránh nộp lại. UUID/trạng thái/kết quả số/thông báo cố định do server sinh; bài hiển thị văn bản người dùng cần escape HTML.

## 7. Đúng ba ý thầy và timeout

| Ý thầy | Chỗ đáp ứng |
|---|---|
| Worker độc lập, làm xong vẫn sống | WorkerServer chạy riêng, while(true) accept tiếp, chỉ đóng socket từng việc |
| Tác vụ nặng luồng riêng, trả View sớm | BO start rồi return; POST redirect ngay, GET dựng View ngắn |
| View thỉnh thoảng hỏi đã xong chưa | JSP refresh GET mỗi1s, GET chỉ find; DONE/FAILED dừng |

HTTP không chờ solve vài phút nữa. Không có nghĩa mọi timeout biến mất: connect BO3s, read BO4phút; Worker đọc input10s, **không** giới hạn thời gian Model.solve. Đặt mốc theo đề; timeout socket không tự hủy công việc ở máy con.

## 8. Deployment và đổi theo đề

~~~text
Máy người dùng --HTTP--> Máy Web/Tomcat            --TCP--> Máy Worker1
Browser                Controller + BO + Job RAM          WorkerServer + Model
                       Thread BO chờ TCP         --TCP--> Máy Worker2
~~~

Một job chọn một máy, không tự chia công thức. Chỉ gửi đường dẫn/key khi Worker truy cập được tệp đó: kho chung hoặc cơ chế truyền tệp đề cho.

| Đề khác chỗ nào? | Phần cần đổi/điền |
|---|---|
| Vẫn nhận long, trả long; khác công thức | Đổi Model.solve theo đề |
| Cho String id = bo.nop(owner, inputKey) | Giữ chữ ký và kiểu trả, không chép submit trả Job |
| Gửi UTF id + inputKey | Cả BO và Worker đúng thứ tự writeUTF/readUTF |
| Cho Xuly extends Thread | Điền nguyên run nếu hỏi run, không bọc Thread mới |
| Yêu cầu tài khoản/DAO/DB | Tra id + owner từ session, không thay bằng Map RAM |
| Bắt hàng đợi/giới hạn Worker | queue/pool, offer nếu HTTP không được chờ; không Thread vô hạn |
| View/URL/trạng thái khác | Theo tên và giao diện đề cho |

Map mất khi Web restart; bản này chưa có DAO/DB hay phục hồi job. Nhóm PDF có DAO và queue nhưng là Worker nội bộ Web, **không tự trở thành Worker TCP chạy máy khác**.

Đọc đề: module thiếu → chữ ký → lớp/DAO đã cho → kiểu/thứ tự protocol → thread nào được chờ → nơi lưu id/owner → điều kiện dừng View.

Không chạy hay biên dịch trong lần sửa này; chỉ rà source. Servlet/JSP cần project Servlet tương ứng nếu bạn tự chạy sau.
