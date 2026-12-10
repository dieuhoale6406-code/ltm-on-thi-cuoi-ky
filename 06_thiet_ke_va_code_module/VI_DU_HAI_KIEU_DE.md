# Một hệ thống, hai cách ra đề

## A. Đề cho thiết kế, yêu cầu code BO

> Model xử lý n mất vài phút. Hãy thiết kế để request trả sớm, dùng TCP Worker trên máy khác và code BO.

Hợp đồng: Controller đã kiểm tra n, gọi BO.submit(n), lấy job.id trả sớm. BO lưu job và mở thread TCP. Worker nhận long, trả boolean+long khi thành công hoặc boolean false+UTF error. Model.solve ở worker. Job/WorkerServer được giả định có sẵn nếu đề chỉ hỏi BO.

```mermaid
flowchart LR
    U[Browser] -->|POST| C[Controller]
    C --> B[BO.submit]
    B -->|Trả Job sớm| C
    B --> T[Thread nền]
    T <-->|TCP| W[WorkerServer / Model.solve]
    T --> J[(Kho job/result)]
    U -->|GET jobId| C
    C --> J
```

Code dùng chính [BO.java](../05_he_thong_MVC/08_mvc_tcp_worker/BO.java); bản rút gọn ở [CODE_GIAY](../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md). Phải có jobs.put, new Thread().start, TCP trong run, result trước DONE, catch thành FAILED và return job ngoài thread. Không join trong submit.

Deployment: Browser ở máy người dùng →HTTP8080→ Web Server có Controller/BO/thread TCP/kho jobs →TCP6001→ máy Worker có WorkerServer/Model.solve. Thêm worker là thêm tiến trình/IP/cổng; không tự chia một phép tính thành nhiều phần.

## B. Đề cho code, yêu cầu suy ra thiết kế

Đoạn trích trong BO, đã lược input validation/giới hạn tải:

```java
Job job = new Job(n, "192.168.1.20:6001");
jobs.put(job.id, job);
new Thread() {
    public void run() {
        try (Socket s = new Socket("192.168.1.20", 6001)) {
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            dos.writeLong(n);
            dos.flush();
            if (!dis.readBoolean()) throw new IOException(dis.readUTF());
            job.result = Long.toString(dis.readLong());
            job.state = "DONE";
        } catch (IOException e) { job.state = "FAILED"; }
    }
}.start();
return job;
```

Giả định n đã kiểm tra, jobs là ConcurrentHashMap và imports/Job đã có. Đây là đoạn trong method submit, không phải file Java độc lập.

| Dấu hiệu | Suy ra |
|---|---|
| new Thread().start | Công việc chạy nền |
| return job ngoài thread | Không đợi solve xong mới return |
| new Socket(IP,6001) | Máy này là TCP Client tới worker |
| writeLong/readBoolean/readLong | Protocol hai phía phải khớp |
| jobs.put và state/result | Có trạng thái/kết quả riêng theo id |
| Không có SQL/DB | Chưa chứng minh lưu bền vững |

Vẽ lại sơ đồ ởA. Nếu hỏi Worker thì code [WorkerServer.java](../05_he_thong_MVC/08_mvc_tcp_worker/WorkerServer.java); nếu hỏi Controller thì code doPost/doGet trong CODE_GIAY. Không cần học một bộ source mới cho thư mục06.
