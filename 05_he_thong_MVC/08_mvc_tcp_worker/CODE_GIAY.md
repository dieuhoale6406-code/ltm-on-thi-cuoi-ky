# Học một luồng cho cả hai lời dặn

**Bốn đoạn cần viết được: Controller, BO mở thread, TCP Client, Worker Server.** Các đoạn dưới là bản trích rút gọn để học giấy, ghép với các lớp của ví dụ đầy đủ; không phải bốn file độc lập tự biên dịch. Các giả định được ghi rõ để không học thuộc một đoạn thiếu ngữ cảnh.

## 1. Câu giải thích — khoảng5 dòng

> Controller gọi hàm xử lý lớn đồng bộ sẽ giữ thread request; client/proxy có thể timeout. Tôi cho BO tạo job, mở thread nền và trả jobId ngay. Thread nền đóng vai TCP Client gửi dữ liệu sang máy Worker. Worker chạy hàm xử lý lớn, trả kết quả để BO lưu vào job. Client dùng request mới hỏi trạng thái/kết quả; nếu có tài khoản thì kiểm tra owner. Cần giới hạn số việc và xử lý worker lỗi.

## 2. Controller theo Servlet

Giả định: `bo` là field được tạo một lần trong init; imports javax.servlet/http hoặc jakarta.servlet/http theo môi trường môn học; đã kiểm tra input. `doPost` nhận việc; `doGet` lấy kết quả. Không thuộc cả javax và jakarta cùng lúc.

```java
protected void doPost(HttpServletRequest req,
                      HttpServletResponse resp) throws IOException {
    long n = Long.parseLong(req.getParameter("n"));
    Job job = bo.submit(n);
    resp.setStatus(202);
    resp.getWriter().print(job.id);
}

protected void doGet(HttpServletRequest req,
                     HttpServletResponse resp) throws IOException {
    Job job = bo.find(req.getParameter("id"));
    if (job == null) { resp.sendError(404); return; }
    String state = job.state;
    resp.getWriter().println(state);
    if (state.equals("DONE") || state.equals("FAILED"))
        resp.getWriter().println(job.result);
}
```

Nếu đề yêu cầu đầy đủ lỗi: validate số/miền trước submit, bắt RejectedExecutionException trả503. Nếu có user: getSession(false), kiểm tra login, submit(owner,n), find(id,owner). Đừng lấy userId từ form rồi coi là đã xác thực.

## 3. BO — đoạn quan trọng nhất

Giả định: có `Map<String,Job> jobs = new ConcurrentHashMap<>();`, Job constructor như source. Một worker cố định cho bản học giấy. Bản đầy đủ BO.java có chọn nhiều worker và giới hạn4 thread.

```java
public Job submit(long n) {
    Job job = new Job(n, "192.168.1.20:6001");
    jobs.put(job.id, job);
    new Thread(() -> {
        job.state = "RUNNING";
        try {
            InetSocketAddress worker =
                new InetSocketAddress("192.168.1.20", 6001);
            long result = TCPWorkerClient.solve(worker, n);
            job.result = Long.toString(result);
            job.state = "DONE";
        } catch (Exception e) {
            job.result = "Worker loi";
            job.state = "FAILED";
        }
    }).start();
    return job;
}
```

`find(id)` chỉ `return jobs.get(id);`. Bản rút gọn này bỏ giới hạn tải để dễ nhớ; khi được hỏi cải thiện tải, nêu semaphore/bounded pool, không tạo vô hạn thread.

## 4. TCP Client — chạy trong thread nền BO

Giả định có java.io.*, java.net.*; đoạn method thuộc lớp TCPWorkerClient.

```java
public static long solve(InetSocketAddress worker, long n)
        throws IOException {
    try (Socket s = new Socket()) {
        s.connect(worker, 3000);
        s.setSoTimeout(10000);
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        DataInputStream in = new DataInputStream(s.getInputStream());
        out.writeLong(n); out.flush();
        if (!in.readBoolean()) throw new IOException(in.readUTF());
        return in.readLong();
    }
}
```

10s là timeout demo. Tác vụ3 phút cần read timeout lớn hơn, nhưng request HTTP ban đầu vẫn trả sớm. Không tự động retry khi chưa thiết kế idempotency.

## 5. Worker TCP Server

Đây là skeleton phần server; `handle` có thể đặt cùng lớp với main. Giả định imports và `Model.solve` đã có.

```java
public static void main(String[] args) throws Exception {
    try (ServerSocket server = new ServerSocket(6001)) {
        while (true) {
            Socket s = server.accept();
            new Thread(() -> handle(s)).start();
        }
    }
}

static void handle(Socket socket) {
    try (Socket s = socket) {
        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        long n = in.readLong();
        long result = Model.solve(n);
        out.writeBoolean(true);
        out.writeLong(result); out.flush();
    } catch (Exception e) { System.out.println(e); }
}
```

Bản giấy trên đóng kết nối nếu solve lỗi; BO nhận EOF và báo FAILED. Bản đầy đủ WorkerServer.java trả boolean false + chuỗi lỗi cho nhánh lỗi nghiệp vụ. Nhánh thành công tương thích cùng TCP client.

## 6. Nhận đề hỏi module nào thì viết phần đó

| Đề yêu cầu | Viết |
|---|---|
| Tối ưu request lâu | Hiện tượng, luồng, Controller trả sớm + BO thread |
| Code BO | submit/find + trạng thái job + đoạn thread TCP Client |
| Code máy con Worker | ServerSocket/accept/handler/read/solve/write/close |
| Code module gửi việc | TCPWorkerClient: connect/gửi/nhận/timeout |
| Vẽ luồng | Submit→jobId; thread→TCP Worker→lưu; GET→kết quả |
| Deployment | Browser, Web Server, Worker1/2; ghi IP/cổng, tiến trình/thread |
| Đọc code suy thiết kế | Chỉ ra thread request, thread BO, TCP client/server, dữ liệu dùng chung |

## 7. Năm lỗi phải tránh

1. `new Thread(...).run()` không tạo thread mới; phải start().
2. start xong rồi join/get ngay trong submit: request vẫn chờ.
3. Gọi TCPWorkerClient trực tiếp từ Controller và nghĩ request đã bất đồng bộ.
4. Cho một biến result dùng chung cho mọi job, không gắn jobId.
5. Nhầm browser với TCP Client: TCP Client ở **BO**, còn browser nói HTTP với Controller.
