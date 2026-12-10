# Code giấy MVC — TCP nằm ngay trong thread BO

Các đoạn dưới là trích theo module, không phải các file độc lập. Source đầy đủ: BO.java, WorkerServer.java, Model.java, Job.java, Controller.java trong cùng thư mục.

## 1. Controller (Servlet)
Giả định bo tạo một lần trong init, input đã kiểm tra. Không đợi worker.
```java
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    long n = Long.parseLong(req.getParameter("n"));
    Job job = bo.submit(n);
    resp.setStatus(202);
    resp.getWriter().print(job.id);
}
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    Job job = bo.find(req.getParameter("id"));
    if (job == null) { resp.sendError(404); return; }
    String state = job.state;
    resp.getWriter().println(state);
    if (state.equals("DONE") || state.equals("FAILED")) resp.getWriter().print(job.result);
}
```
Nếu đề yêu cầu đăng nhập, lấy owner từ session và kiểm tra find(id,owner). Đầu vào sai trả400; quá tải trả503. Những nhánh này có trong bản tham khảo đầy đủ tương ứng, không coi đoạn trích ngắn là toàn bộ xử lý lỗi.

## 2. BO: tạo việc, mở thread, TCP gửi/nhận ngay trong run
Giả định có `Map<String,Job> jobs = new ConcurrentHashMap<>();` và lớp Job như source. Đoạn giấy chọn một worker cố định; bản BO.java có luân phiên và giới hạn4 việc.
```java
public Job submit(long n) {
    Job job = new Job(n, "192.168.1.20:6001");
    jobs.put(job.id, job);
    Thread t = new Thread() {
        public void run() {
            job.state = "RUNNING";
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("192.168.1.20", 6001), 3000);
                s.setSoTimeout(10000);
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
                DataInputStream in = new DataInputStream(s.getInputStream());
                out.writeLong(n);
                out.flush();
                if (!in.readBoolean()) throw new IOException(in.readUTF());
                job.result = Long.toString(in.readLong());
                job.state = "DONE";
            } catch (Exception e) {
                job.result = "Worker loi";
                job.state = "FAILED";
            }
        }
    };
    t.start();
    return job;
}
```
find(id) chỉ trả jobs.get(id). Tối đa4 việc và giới hạn kho kết quả được giữ trong BO.java; bản rút gọn này bỏ phần quản lý tải để tập trung luồng. Timeout10s cho demo3s; nếu solve3 phút, tăng timeout kết nối đọc BO–worker phù hợp. Request HTTP ban đầu vẫn trả sớm.

## 3. Worker: main nhận kết nối, run nhận số/xử lý/trả lời
```java
public static void main(String[] args) throws Exception {
    ServerSocket server = new ServerSocket(6001);
    while (true) {
        Socket s = server.accept();
        new XuLyWorker(s).start();
    }
}
```
Trong lớp XuLyWorker extends Thread:
```java
Socket socket;
XuLyWorker(Socket socket) { this.socket = socket; }
public void run() {
    try (Socket s = socket) {
        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        long n = in.readLong();
        long result = Model.solve(n);
        out.writeBoolean(true);
        out.writeLong(result);
        out.flush();
    } catch (Exception e) { System.out.println(e); }
}
```
Model.solve là hàm nghiệp vụ lớn mà đề mô tả, nên vẫn giữ ở Model. Với phép in hoa đơn giản của bài TCP/UDP, viết `str.toUpperCase()` ngay tại chỗ, không cần tạo hàm như vậy. Bản WorkerServer.java có nhánh false + thông báo lỗi nghiệp vụ; bản trích đóng socket khi lỗi, BO nhận EOF và báo FAILED.

## 4. Nhớ đúng các vai trò
- Browser là HTTP client. TCP client nằm ở thread nền BO.
- Worker là TCP server riêng; có thể ở máy khác.
- start() tạo thực thi mới; run() trực tiếp hoặc join() ngay sẽ không đạt mục tiêu phản hồi sớm.
- Không dùng chung một biến result cho mọi yêu cầu: phải có jobId và state riêng.
- Vẽ deployment: Browser —HTTP8080→ Web Server/BO —TCP6001→ Worker/Model.
