# Một hệ thống, hai cách ra đề

**Đây là ví dụ luyện do tôi biên soạn, không phải khuôn chép nguyên xi cho mọi đề.** Trước khi viết một hàm, nhìn chỗ gọi hàm đó và phần nhận/trả dữ liệu của module bên kia. Giữ đúng hợp đồng đề cho; kiến trúc giúp chọn vị trí xử lý, không tự quyết định mọi tên hàm/kiểu dữ liệu.

## A. Đề cho thiết kế, yêu cầu code BO

> Model xử lý n mất vài phút. Hãy thiết kế để request trả sớm, dùng TCP Worker trên máy khác và code BO.

Hợp đồng: Controller đã kiểm tra n, gọi BO.submit(n), lấy job.id trả sớm. BO lưu/enqueue Job, thread BO đã chạy từ lúc bật app. Worker nhận long, trả long kết quả; lỗi thì đóng Socket, BO bắt lỗi và ghi FAILED. Model.solve ở worker. Job/WorkerServer được giả định có sẵn nếu đề chỉ hỏi BO. Đây là cùng protocol long → long của source08, không còn cờ boolean của bản cũ.

```mermaid
flowchart LR
    U[Browser] -->|POST| C[Controller]
    C --> B[BO.submit]
    B -->|Trả Job sớm| C
    B --> Q[Queue]
    Q --> T[BO Thread đã start]
    T <-->|TCP| W[WorkerServer / Model.solve]
    T --> J[(Kho job/result)]
    U -->|GET jobId| C
    C --> J
```

Code dùng chính [BO.java](../05_he_thong_MVC/08_mvc_tcp_worker/BO.java); bản rút gọn ở [CODE_GIAY](../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md). Phải có jobs.put/queue.add/return trong submit; BO.start một lần lúc bật app; run queue.take/TCP/result trước DONE/catch FAILED bên trong vòng lặp. Không join trong submit.

Deployment: Browser ở máy người dùng →HTTP8080→ Web Server có Controller/BO/thread TCP/kho jobs →TCP6001→ máy Worker có WorkerServer/Model.solve. Thêm worker là thêm tiến trình/IP/cổng; không tự chia một phép tính thành nhiều phần.

## B. Đề cho code, yêu cầu suy ra thiết kế

Đoạn trích của ba module, n đã kiểm tra, Job và static queue/jobs đã cho:

~~~java
// Khởi tạo app:
new BO("192.168.1.20", 6001).start();
// BO.submit:
Job job = new Job(n);
jobs.put(job.id, job);
queue.add(job);
return job;
// Trong BO.run, đã có vòng lặp và catch interrupt:
Job job = queue.take();
job.state = "RUNNING";
try (Socket s = new Socket("192.168.1.20", 6001)) {
    s.setSoTimeout(240000);
    DataInputStream dis = new DataInputStream(s.getInputStream());
    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
    dos.writeLong(job.input);
    dos.flush();
    job.result = Long.toString(dis.readLong());
    job.state = "DONE";
} catch (IOException e) { job.state = "FAILED"; }
~~~

| Dấu hiệu | Suy ra |
|---|---|
| BO extends Thread, start một lần | Có BO chạy nền sống lâu |
| queue.add rồi return Job | Submit không đợi xử lý |
| queue.take trong run | BO lấy/chờ việc, không giữ HTTP request |
| new Socket(IP,6001) | BO là TCP Client của máy con |
| writeLong/readLong | Protocol long→long khớp hai đầu |
| jobs.put và state/result | Trạng thái riêng theo id trong RAM |
| Không SQL/DB | Chưa chứng minh lưu bền vững |

Vẽ lại sơ đồ ởA. Nếu hỏi Worker thì code [WorkerServer.java](../05_he_thong_MVC/08_mvc_tcp_worker/WorkerServer.java); nếu hỏi Controller thì code doPost/doGet trong CODE_GIAY. Không cần học một bộ source mới cho thư mục06.

## C. Khuyết một module: đọc đúng 4 điều trước khi điền

| Đọc từ đề | Ví dụ | Điều phải giữ |
|---|---|---|
| Ai gọi? Hàm nào đang thiếu? | `String id = bo.nop(owner, inputKey)` | nop nhận đúng tham số và trả String id; không trả Job như ví dụ số |
| Module bên kia đọc/ghi gì? | Worker readUTF hai lần: id rồi inputKey | BO writeUTF hai lần cùng thứ tự, không đổi một đầu thành long |
| Đang ở Thread nào? | Đề đã cho Xuly extends Thread và start() | Chỉ điền run; nếu là submit trên request thì nộp việc/mở nền và trả sớm |
| Trạng thái được lưu ở đâu? | DAO/DB, owner từ session | Dùng module đó và kiểm tra đúng owner; không tạo một biến result chung |

Chữ ký hàm gồm **tên, tham số, kiểu trả và ngoại lệ**. Nếu đề cho cả lớp/caller, bám những thứ đó để ghép được. Nếu chỉ cho sơ đồ chưa có giao thức thì ghi rõ hợp đồng mình chọn trước khi viết code.

## D. Ví dụ đổi bài toán mà không nhầm giao thức

**Trường hợp1: vẫn long → long, chỉ đổi phép tính.** Thay thân Model.solve nếu đề hỏi Model; BO/Worker vẫn gửi/nhận long. Không tự đổi Socket, Job và Controller khi đề không cần.

**Trường hợp2: bộ5 đề dùng id và khóa tệp dạng String.** Các đoạn sau chỉ minh họa phần TCP ở hai tiến trình; id/inputKey và hàm xuLyNang phải do đề cung cấp hoặc bạn khai báo đúng module. Không dán nguyên vào lớp Job(long) rồi coi đã chuyển xong bài toán.

BO, bên trong Thread nền đã có dis/dos:

```java
dos.writeUTF(id);
dos.writeUTF(inputKey);
dos.flush();
if (!dis.readUTF().equals(id)) throw new IOException("Sai ma viec");
String resultKey = dis.readUTF();
// Gọi DAO lưu resultKey cho đúng id/owner, rồi DONE theo hợp đồng đề.
```

Worker, bên trong handler đã có dis/dos:

```java
String id = dis.readUTF();
String inputKey = dis.readUTF();
String resultKey = xuLyNang(inputKey); // Hàm nghiệp vụ đề cho/đề hỏi.
dos.writeUTF(id);
dos.writeUTF(resultKey);
dos.flush();
```

Nếu tự thiết kế toàn hệ thống thì kiểu input/result trong Job, chữ ký BO/Model và chỗ hiển thị cũng phải phù hợp String. Nếu đề đã cho sẵn các lớp ấy thì dùng nguyên, chỉ điền module thiếu. **inputKey không tự chuyển nội dung tệp qua máy khác**: đề cần kho tệp dùng chung hoặc module truyền byte nếu Worker phải mở tệp đó.

## E. Các lỗi cần kiểm ngay trước khi nộp

1. Hàm có trả đúng kiểu mà caller đang dùng không? Đừng trả job.id nếu caller cần Job, hoặc ngược lại.
2. Mỗi write có read cùng kiểu và cùng thứ tự ở phía kia không? Chỉ read một lần cho một trường dữ liệu.
3. Nếu hỏi xử lý nền: start/nộp queue rồi trả; không join/get/chờ read trong thread request. Nếu đã ở run thì không cần bọc thêm Thread.
4. Result lưu trước DONE; lỗi chuyển FAILED theo tên trạng thái đề cho. Trạng thái gắn đúng id/owner.
5. GET/refresh không tạo Job mới; WorkerServer không thoát sau một job. Timeout đọc chọn theo công việc, không coi timeout là đã hủy solve.

Source minh họa không thể bảo đảm áp dụng nguyên xi cho đề chưa biết. Điều cần luyện là đọc hợp đồng và điền đúng phần được hỏi. [MVC theo5 đề luyện](../05_he_thong_MVC/THEO_5_DE_LUYEN.md) là ví dụ thực tế về cùng kiến trúc nhưng khác dữ liệu/giao thức.
