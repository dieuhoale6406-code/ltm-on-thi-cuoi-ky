# MVC–Worker: bản đầy đủ để tra khi luyện module

**Muốn học ngắn:** mở [5 đề khuyết một module](../luyen-dien-module.html) trước. Mỗi bài chỉ có một khối cần điền; file này để tra source, không yêu cầu học thuộc toàn bộ.

**Nguồn:** kiến trúc bám lời dặn của thầy bạn chép trong chat. Toàn bộ code dưới do tôi biên soạn, không phải source thầy. Bài tính n², Job trong RAM, các cổng và giới hạn số việc là lựa chọn minh họa của tôi.

**Phạm vi áp dụng:** đây là một ví dụ MVC có tác vụ lâu, BO mở Thread gửi TCP tới Worker độc lập rồi View hỏi lại. Không phải mã dùng nguyên xi cho mọi đề. `long n`, `long result`, Map RAM, `/jobs`, tên trạng thái và các giới hạn là hợp đồng của ví dụ này; đề cho khác thì theo đề. Nếu chỉ thiếu một hàm, giữ chữ ký/các lớp đề cho, chỉ viết phần thiếu; không thay cả hệ thống bằng ví dụ n². [Cách nhận module và đổi theo đề](../../06_thiet_ke_va_code_module/VI_DU_HAI_KIEU_DE.md).

**Trước khi chép code:** Job là lớp do ví dụ khai báo ở mục4 và trong [Job.java](Job.java), không có sẵn trong Java. Mỗi public class của source đầy đủ là một file riêng trong cùng project. Nếu IDE không nhận Job, mở [MVC-Worker.code-workspace](MVC-Worker.code-workspace); không tự thêm import Job từ thư viện Java. Các method Servlet/JSP dưới đây là đoạn trích học giấy, khác adapter JDK HTTP trong Controller.java.

**Học nhanh:** thuộc Controller ở mục 2, thân run của BO ở mục 3 và phần accept/run của Worker ở mục 5 trước. Job/Model chỉ cần hiểu dữ liệu và vai trò. Các giới hạn tải trong BO được ghi rõ là phần mở rộng.

## 1. Nhớ luồng trước khi nhớ code

```text
Browser --HTTP--> Controller --> BO.submit(n)
                                  | tạo Job + start Thread
Browser <--202 + View + jobId------| trả ngay

Thread BO --TCP: long n--> Worker --Model.solve--> long kết quả
Thread BO lưu result, rồi state = DONE (lỗi thì FAILED)

View tự gọi GET id mỗi 1 giây --> Controller --> BO.find(id) --> trạng thái/kết quả
```

Không gọi solve, không chờ readLong, không join trong Controller. Chờ TCP nằm ở thread nền của BO. Worker là chương trình ServerSocket ở máy con, không phải tên khác của thread BO.

## 2. Controller: đoạn trích Servlet

Giả định Servlet ánh xạ `/jobs`, BO đã khởi tạo **một lần**. BO kiểm tra n trong miền0..10^9; Controller bắt input sai và kiểm tra id trước khi tìm. Imports/lớp Servlet do đề cung cấp hoặc tự viết theo yêu cầu (`javax.servlet.*`, `javax.servlet.http.*`, `java.io.*`). Đây là đoạn trích module, không phải file Java độc lập. `trang_thai.jsp` bên dưới nằm ở thư mục gốc webapp.

POST nộp việc **một lần**, rồi forward ngay sang View; forward chỉ dựng trang ngắn, không chờ solve. View chứa URL GET rõ ràng để lần tải sau chỉ hỏi kết quả, không gửi lại POST.

```java
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    try {
        Job job = bo.submit(Long.parseLong(req.getParameter("n")));
        resp.setStatus(202);
        String state = job.state;
        req.setAttribute("id", job.id);
        req.setAttribute("state", state);
        req.setAttribute("result", state.equals("DONE") || state.equals("FAILED") ? job.result : "");
        req.getRequestDispatcher("/trang_thai.jsp").forward(req, resp);
    } catch (java.util.concurrent.RejectedExecutionException e) {
        resp.sendError(503);
    } catch (IllegalArgumentException e) {
        resp.sendError(400);
    }
}

protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
    String id = req.getParameter("id");
    if (id == null || id.isEmpty()) { resp.sendError(400); return; }
    Job job = bo.find(id);
    if (job == null) { resp.sendError(404); return; }
    String state = job.state;
    resp.setHeader("Cache-Control", "no-store");
    req.setAttribute("id", job.id);
    req.setAttribute("state", state);
    req.setAttribute("result", state.equals("DONE") || state.equals("FAILED") ? job.result : "");
    req.getRequestDispatcher("/trang_thai.jsp").forward(req, resp);
}
```

Chỉ cần thuộc: POST nộp việc và trả mã; GET chỉ đọc việc đã lưu. Nếu input chưa được kiểm tra thì phải kiểm tra/nhận lỗi và trả 400. Nếu đề có đăng nhập thì kiểm tra session và owner, không trả job của người khác.

### View: trang_thai.jsp tự hỏi lại, dừng khi xong/lỗi

```jsp
<%@ page contentType="text/html; charset=UTF-8" %>
<%
String state = (String) request.getAttribute("state");
if (state == null) { response.sendError(404); return; }
%>
<!doctype html>
<html><head>
<% if (!state.equals("DONE") && !state.equals("FAILED")) { %>
    <meta http-equiv="refresh"
          content="1;url=<%= request.getContextPath() %>/jobs?id=<%= request.getAttribute("id") %>">
<% } %>
</head><body>
<p>Ma viec: ${id}</p>
<p>Trang thai: ${state}</p>
<p>Ket qua: ${result}</p>
</body></html>
```

`content="1;url=..."` bảo trình duyệt sau1 giây tải URL **GET /jobs?id=...**. Mỗi GET chỉ find rồi trả View mới; chưa xong thì trang mới lại có meta refresh. DONE/FAILED thì không sinh meta refresh, nên dừng hỏi. Các giá trị id/state/result của demo do Server sinh (UUID, trạng thái cố định, kết quả số/thông báo lỗi cố định); khi hiển thị dữ liệu người dùng trong bài khác cần escape HTML.

Hai method cố ý đặt thuộc tính và forward trực tiếp, không giấu phần hiển thị trong hàm tiện ích dùng chung. Bản `Controller.java` chạy JDK HTTP dùng `View.java` thay JSP nhưng giữ cùng luồng; không ghép nguyên đoạn Servlet vào lớp HttpHandler đó.

## 3. BO: 6 bước cần nhớ

1. Tạo Job và lưu vào jobs.
2. Mở `new Thread() { public void run() { ... } }.start()`.
3. Trong run: RUNNING → Socket → dis/dos → writeLong → flush → readLong.
4. Lưu kết quả trước khi ghi DONE; lỗi thì FAILED.
5. Ngoài thread: return job ngay.
6. find(id) chỉ jobs.get(id), không chạy lại solve.

Source BO đầy đủ được chép bên dưới, không có giao thức khác. Các dòng kiểm tra 100 job/4 việc, đếm running và chọn worker luân phiên là phần quản lý tải **tôi bổ sung**. Khi đề chỉ hỏi thân thread, viết phần run; không cần chép constructor/danh sách worker nếu đề đã cho sẵn.

```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private int nextWorker, running;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty())
            throw new IllegalArgumentException("Can it nhat mot worker");
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L)
            throw new IllegalArgumentException("Sai input");
        if (jobs.size() >= 100 || running >= 4)
            throw new RejectedExecutionException("BUSY");
        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size();
        Job job = new Job(n, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);
        running++;
        try {
            new Thread() {
                public void run() {
                    job.state = "RUNNING";
                    try (Socket s = new Socket()) {
                        s.connect(worker, 3000);
                        s.setSoTimeout(240000); // Chờ đọc tối đa 4 phút; demo solve chỉ mất 3 giây.
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        dos.writeLong(n);
                        dos.flush();
                        job.result = Long.toString(dis.readLong());
                        job.state = "DONE";
                    } catch (Exception e) {
                        job.result = "Worker loi";
                        job.state = "FAILED";
                    } finally {
                        synchronized (BO.this) {
                            running--;
                        }
                    }
                }
            }.start();
        } catch (RuntimeException e) {
            jobs.remove(job.id);
            running--;
            throw e;
        }
        return job; // Không chờ thread nền, không join().
    }

    public Job find(String id) {
        if (id == null || id.isEmpty())
            return null;
        return jobs.get(id);
    }
}
```

## 4. Job: mỗi yêu cầu có mã và kết quả riêng

```java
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
```

`volatile` giúp thread HTTP nhìn thấy trạng thái/kết quả được thread BO cập nhật. Không dùng một biến result chung cho mọi người. Giữ `String state = job.state` khi trả status để một phản hồi dùng một trạng thái đã đọc.

## 5. Worker: khung TCP quen thuộc, một input/một output

```java
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;

public class WorkerServer {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 6001 : Integer.parseInt(args[0]);
        try (ServerSocket server = new ServerSocket(port)) {
            while (true) {
                Socket s = server.accept();
                new Thread() {
                    public void run() {
                        try (s) {
                            s.setSoTimeout(10000); // Chờ nhận input, không giới hạn solve().
                            DataInputStream dis = new DataInputStream(s.getInputStream());
                            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                            dos.writeLong(Model.solve(dis.readLong()));
                            dos.flush();
                        } catch (Exception e) { System.out.println("Dong ket noi: " + e); }
                    }
                }.start();
            }
        }
    }
}
```

`dos.writeLong(Model.solve(dis.readLong()))` nhận n → solve → gửi kết quả. Bỏ boolean thành công và chuỗi lỗi của phiên bản trước để giao thức dễ thuộc. Nếu solve lỗi, Worker đóng socket; BO đọc EOF/lỗi hoặc timeout rồi ghi FAILED. Không có kết quả số giả để báo lỗi.

## 6. Model: giữ hàm lớn vì đây là đối tượng đề hỏi

```java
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
```

Giữ Model.solve để thể hiện nghiệp vụ chạy ở Worker. Sleep 3 giây và n² chỉ là giả lập do tôi chọn, không phải thuật toán thầy yêu cầu. BO đọc tối đa 240000 ms = 4 phút, đủ cho ví dụ xử lý khoảng 3 phút; đây là timeout mỗi lần đọc, không tự hủy solve.

## 7. Deployment cần vẽ

```text
Máy người dùng       Máy Web                       Máy con
Browser --HTTP8080--> Controller + BO --TCP6001--> Worker + Model
                     Job lưu tại Web
                     Thread nền chờ TCP
```

Có Worker2 thì thêm nhánh TCP tới máy Worker2; mỗi job chọn một worker. Một job không tự bị chia đôi. Chạy hai worker cùng laptop chỉ mô phỏng hai tiến trình.

## 8. Đối chiếu 3 ý thầy nhấn mạnh

| Ý thầy                               | Chỗ đáp ứng                                                                                                                                                                         |
| ------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Worker độc lập, POST xong không chết | WorkerServer là tiến trình riêng; main có while(true) accept tiếp. Xong một job chỉ đóng Socket s và kết thúc Thread xử lý job đó, không đóng ServerSocket hoặc thoát chương trình. |
| Tác vụ nặng chạy riêng, trả View sớm | BO start Thread rồi return Job; Controller forward View ngay, không join/get/readLong chờ kết quả trong request. Phần readLong nằm trong run của BO.                                |
| View lâu lâu tải lại xem xong chưa   | JSP trên GET theo id mỗi1s; Controller chỉ find. DONE/FAILED dừng refresh. Không gọi submit/solve lại khi tải View.                                                                 |

**Timeout nào đã được giải quyết?** Request HTTP không còn phải giữ mở suốt lúc solve vài phút. Không có bảo đảm mọi loại timeout biến mất: BO vẫn giới hạn connect3s/read4 phút; Worker chờ input10s, không phải chỉ được solve10s. Việc có thể chạy lâu hơn4 phút thì phải đặt read timeout BO phù hợp hoặc thiết kế lấy kết quả riêng.

**DAO/DB trong hình thầy:** bản demo này giữ Job ở Map RAM của BO để học luồng; chưa có DAO/DB lưu bền. Kết thúc POST không xóa Job và không giết Worker. Nhưng restart Web Server làm mất Map; restart Worker cũng có thể làm mất việc đang chạy. Nếu đề bắt lưu DB/owner/queue thì bổ sung đúng module, không gọi bản RAM là đã có DB.

**Không cần thuộc:** parser HTTP, HTML, WebMain, UUID và cấu hình pool. Nếu đề cho protocol `id + inputKey` như bộ 5 đề luyện thì theo đúng đề, xem [bảng đối chiếu](../THEO_5_DE_LUYEN.md); không trộn với long → long của bài minh họa này.

## 9. Gặp đề khuyết module: giữ luồng, đối chiếu hợp đồng

| Đề khác chỗ nào? | Phần cần đổi/điền |
|---|---|
| Vẫn nhận long, trả long; chỉ khác công thức | Nếu hỏi Model thì đổi thân solve; phần TCP có thể giữ nguyên |
| Cho sẵn `String id = bo.nop(owner, inputKey)` | Giữ nop với tham số/kiểu trả đúng đề; không chép submit(long) trả Job vào đó |
| Worker nhận/trả UTF id + key | BO và Worker cùng đúng thứ tự writeUTF/readUTF theo đề; không dùng writeLong/readLong của ví dụ n² |
| Đã có Xuly extends Thread và main gọi start | Điền thân run; không tạo thêm Thread chỉ để bọc lại công việc |
| Cho sẵn DAO/DB hoặc yêu cầu kết quả theo account | Gọi đúng DAO và kiểm tra owner từ session theo đề; không thay bằng Map không có owner |
| Bắt hàng đợi hoặc giới hạn số việc | Nộp vào queue/pool được cho; không tạo Thread vô hạn và gọi đó là hàng đợi |
| Trả View/JSON/redirect, URL hoặc tên trạng thái khác | Dùng cách trả và tên đề cho; View hỏi đúng id, đúng URL, dừng theo trạng thái kết thúc của đề |

Luồng cần giữ cho dạng thầy nhấn mạnh: **request không chờ tác vụ nặng; có mã việc để tìm đúng kết quả; WorkerServer tiếp tục nhận việc; tải lại chỉ tra cứu; lỗi có trạng thái kết thúc.** Tách nhiều máy, queue, DAO hay account là yêu cầu theo từng đề, không mặc định có đủ trong demo RAM này.

Trước khi nộp, tự hỏi: (1) hàm có đúng tên/tham số/return như chỗ gọi không; (2) hai đầu TCP có khớp kiểu và thứ tự không; (3) phần chờ solve/read nằm ở Thread nền chưa; (4) kết quả gắn đúng id/owner chưa; (5) GET chỉ find và Worker còn accept chưa. Nêu rõ giả định nếu đề chưa cung cấp một hợp đồng cần thiết; không tự bịa tên hàm/DAO rồi coi là đã có.
