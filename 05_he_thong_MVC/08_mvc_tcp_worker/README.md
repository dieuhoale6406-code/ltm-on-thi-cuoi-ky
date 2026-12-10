# MVC–BO–Thread–TCP Worker: bản ôn do tôi biên soạn

## Nếu IDE báo `Job cannot be resolved to a type`

`Job` là lớp trong [Job.java](Job.java), không phải lớp có sẵn của Java. Tám file Java ở thư mục này phải được IDE nhận là **cùng một project/source folder**. Mục này đã có `.project`, `.classpath` và cấu hình mức Java17 riêng để nhận các lớp; không cần thêm `import java.util.Job` hoặc tự tạo lớp Job trùng.

**VS Code:** mở [MVC-Worker.code-workspace](MVC-Worker.code-workspace) bằng File → Open Workspace from File. Workspace chỉ chứa mục08, bật source root đúng thư mục và đã tắt auto-build. Nếu IDE vẫn giữ marker cũ, dùng Developer: Reload Window để nạp lại project; không cần bấm Run/Build. Không sửa package hoặc đổi tên các lớp để chữa lỗi chưa nhận source path.

**Eclipse:** import Existing Projects into Workspace, chọn thư mục08 này; dùng JDK17 trở lên. Nếu chỉ muốn đọc source, giữ Project → Build Automatically ở trạng thái tắt. Không import tất cả bài TCP/UDP trong repo thành một project duy nhất vì các bài cố ý có lớp trùng tên.

Các file Java thực tế là demo **JDK HTTP**; đoạn Servlet/JSP trong CODE_GIAY là module để học viết giấy, không dán thay nguyên vào Controller implements HttpHandler khi chưa có project Servlet và thư viện tương ứng.

> **Nguồn và phạm vi:** Bám hai lời dặn MVC–BO mở Thread–TCP Worker bạn cung cấp; toàn bộ source và bài n² do tôi biên soạn. Học chính: CODE_GIAY. UUID, RAM, giới hạn100 bản ghi, chọn worker luân phiên, JDK HTTP và HTML do tôi thêm; không phải yêu cầu mặc định. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

TCP gửi/nhận nằm ngay trong run của thread BO; WorkerServer dùng main + Thread.run, không có handle/serve riêng. TCPWorkerClient.java chỉ là chương trình main tham khảo, BO không gọi lớp này. Model.solve giữ vì đề đang hỏi hàm nghiệp vụ lớn trong Model.

# Ví dụ đầy đủ: MVC → BO mở thread → TCP Worker

**Bám hai lời dặn bạn cung cấp; source không phải nguyên văn của thầy.** Chỉ học một bài toán: nhận số n, giả lập xử lý lớn rồi trả n². Giữ nguyên kiến trúc khi thay n² bằng chuyển video, kiểm tra đạo văn hoặc giải bài toán lớn.

**Học [24 bài khuyết nguyên module](../luyen-dien-module.html)** hoặc [bản in](../DE_KHUYET_MODULE.md); CODE_GIAY đã rút gọn cả BO/Worker/Servlet.

Không cần biên dịch/chạy để học. Ví dụ này được bổ sung theo yêu cầu đọc source, **chưa chạy kiểm thử**. Chỉ dẫn chạy ở cuối nếu bạn muốn tự thực hiện.

**Đối chiếu ba ý thầy vừa nhấn mạnh:** WorkerServer chạy riêng và tiếp tục accept sau mỗi job; BO mở Thread rồi trả View sớm; View GET theo jobId mỗi1s đến DONE/FAILED. [CODE_GIAY.md](CODE_GIAY.md) đã có Controller Servlet POST redirect sang GET rồi forward JSP tự tải lại, kèm bảng đối chiếu ba ý thầy. Sơ đồ thầy có DAO/DB; source demo vẫn giữ Job trong Map RAM, không được coi đó là đã triển khai DAO/DB lưu bền.

## 1. Hai lời dặn là hai mức của cùng một cách cải thiện

| Yêu cầu | Cách trả lời |
|---|---|
| Model chạy vài phút: hiện tượng gì? | Request chờ lâu, có thể timeout; thread request bị giữ. Nhiều request có thể cạn tài nguyên tùy tải. |
| Cải thiện có code | BO mở thread nền, trả jobId sớm; xử lý xong lưu kết quả; client gửi request mới để xem. |
| Tách sang máy con Worker | Thread nền trong BO có đoạn TCP Client trực tiếp, gửi input sang Worker TCP Server; worker chạy Model.solve. |
| Vẽ luồng | Vẽ các bước submit, gửi TCP, nhận kết quả, lưu trạng thái và tra cứu. |
| Deployment | Vẽ Browser/Web Server/Worker1/Worker2 nằm ở đâu; ghi HTTP8080, TCP6001/6002. |
| Code một module | Chỉ viết phần được hỏi: Controller, BO, TCP Client, Worker hoặc status. Nêu hợp đồng với module khác. |

**Đừng ôn cả hai cách như hai hệ thống rời nhau.** Thread nền là bước tách khỏi request; TCP là bước chuyển công việc sang máy khác. Có thể kết hợp cả hai.

## 2. Thứ tự đọc source — học bản giấy trước

Mở [CODE_GIAY.md](CODE_GIAY.md) trước; phần dưới là source đầy đủ và tùy chọn web. Không cần đọc hết parser/HTML.

1. [Model.java](Model.java): nghiệp vụ giả lập tốn3s. Đọc trong1 phút.
2. [WorkerServer.java](WorkerServer.java): nhận long n → solve → gửi long kết quả. Khoảng5 phút.
3. [TCPWorkerClient.java](TCPWorkerClient.java): ví dụ TCP riêng, toàn bộ trong main. Đoạn tương tự đã viết trực tiếp trong thread của BO, không có hàm solve bọc kết nối. Khoảng5 phút.
4. [BO.java](BO.java): tạo job, chọn worker, start thread nền, trả job ngay. **Phần quan trọng nhất**, khoảng10 phút.
5. [Controller.java](Controller.java): POST gọi BO; GET chỉ hỏi trạng thái. Khoảng5 phút.
6. [Job.java](Job.java), [View.java](View.java), [WebMain.java](WebMain.java): dữ liệu, giao diện và khởi tạo. Khoảng4 phút; không cần thuộc HTML.
7. Che source, vẽ lại luồng rồi đọc [CODE_GIAY.md](CODE_GIAY.md), khoảng5 phút.

## 3. Luồng xử lý

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as Controller / thread HTTP
    participant B as BO
    participant T as Thread nền / TCP Client
    participant W as Worker TCP Server
    participant M as Model trên Worker
    U->>C: POST n=12
    C->>B: submit(12)
    B->>B: Tạo jobId, lưu PENDING
    B->>T: start() — không join
    B-->>C: Trả Job ngay
    C-->>U: HTTP303 redirect /?id=jobId (GET trả View)
    T->>T: state = RUNNING
    T->>W: TCP gửi long12
    W->>M: solve(12)
    Note over M: Xử lý lớn; demo chờ3 giây
    M-->>W: 144
    W-->>T: long144
    T->>B: result=144, rồi state=DONE
    U->>C: GET /?id=jobId
    C->>B: find(jobId)
    B-->>C: DONE +144
    C-->>U: Hiển thị kết quả
```

BO trả Job và thread nền có thể bắt đầu chạy theo bất kỳ thứ tự lập lịch nào. Điều bảo đảm là **Controller không đợi kết quả solve**. GET có thể thấy PENDING, RUNNING hoặc đã DONE nếu việc kết thúc nhanh.

Trong lúc solve, Browser có thể gửi nhiều GET thấy RUNNING. Mỗi GET kết thúc nhanh; không giữ một request chờ suốt3 phút. Trang demo tự hỏi lại sau1s bằng GET, không gửi lại POST tạo việc mới.

## 4. Deployment — sơ đồ triển khai

```mermaid
flowchart LR
    subgraph A[Máy người dùng]
        U[Browser]
    end
    subgraph B[Máy Web Server — ví dụ 192.168.1.10]
        C[Controller HTTP8080]
        BO[BO + kho Job trong RAM]
        T[Thread nền đóng vai TCP Client]
        C --> BO
        BO --> T
    end
    subgraph C1[Máy Worker1 — ví dụ 192.168.1.20]
        W1[WorkerServer TCP6001]
        M1[Model.solve]
        W1 --> M1
    end
    subgraph C2[Máy Worker2 — ví dụ 192.168.1.21]
        W2[WorkerServer TCP6002]
        M2[Model.solve]
        W2 --> M2
    end
    U <-->|HTTP| C
    T <-->|TCP — chọn một worker cho mỗi job| W1
    T <-->|TCP| W2
```

- Máy Web Server có các **thread HTTP** để nhận request và các **thread nền BO** để chờ worker. Đây là hai vai trò khác nhau.
- Worker là **tiến trình Java riêng**, có thể nằm trên máy khác. WorkerServer lại có handler/thread để xử lý kết nối TCP.
- Chạy6001 và6002 trên cùng một laptop chỉ mô phỏng hai worker bằng hai tiến trình. Chưa phải hai máy vật lý.
- BO luân phiên chọn worker1/2. Không tự chia một job thành hai nửa, không tự tìm worker ít tải, không tự failover.

## 5. Model có phải chỉ là database không?

Không. Model/lớp nghiệp vụ có thể có tính toán, thao tác file hoặc truy cập DB. Trong ví dụ: Job là dữ liệu; BO điều phối; Model.solve là hàm xử lý lớn nằm trên worker; đây là phần nghiệp vụ thực sự của mô hình MVC, không phải hàm bọc in hoa của bài TCP/UDP. Nếu dùng cách đặt tên BO/DAO/Bean trong môn học: Job tương ứng Bean; BO là nghiệp vụ/điều phối; kho jobs có thể đổi thành DAO lưu DB. Không cần thêm DB để hiểu luồng này.

## 6. Phần trước tối ưu khác gì?

Controller đồng bộ có thể như sau (đoạn trích, không nằm trong đường xử lý đang chạy):

```java
long result = Model.solve(n); // Thread request chờ vài phút.
response.getWriter().print(result);
```

Một cách trả jobId sau cải thiện (đoạn trích, khác redirect PRG của bản hiện tại):

```java
Job job = bo.submit(n);       // Mở thread nền rồi trả ngay.
response.setStatus(202);
response.getWriter().print(job.id);
```

Phần chờ kết quả chuyển vào **thread nền của BO**. Nếu đặt đoạn TCP connect/gửi/nhận ngay trong Controller rồi chờ worker, request vẫn chờ. Nếu mở thread rồi join/get ngay trong Controller/BO.submit, request cũng vẫn chờ.

## 7. Vì sao dùng JDK HTTP thay Servlet/JSP trong bản này?

Để ví dụ đầy đủ không cần Maven, Tomcat hoặc thư viện tải thêm. Controller implements HttpHandler thay HttpServlet; View dựng HTML thay JSP. **Luồng MVC và TCP không thay đổi.** Nếu đề yêu cầu Servlet, học bản Controller trong CODE_GIAY.md; không cần viết lại BO/TCPWorkerClient/WorkerServer/Model.

## 8. Giao thức TCP phải thống nhất

Một job dùng một kết nối, không cần gửi jobId sang worker vì BO đã giữ id cho kết nối đó:

| Chiều | Dữ liệu |
|---|---|
| BO → Worker | writeLong(n), flush |
| Worker → BO | writeLong(result), flush |
| Worker lỗi | Đóng kết nối; BO bắt lỗi khi đọc và ghi FAILED |

Không đọc result bằng readUTF nếu worker ghi long. close sau một job. Nếu cần nhiều job trên một kết nối hoặc phản hồi không theo thứ tự thì bổ sung requestId và framing.

## 9. Phần tự bổ sung và giới hạn — không mặc định là yêu cầu đề

- Demo giải bài toán một người dùng; chưa có đăng nhập/owner. Nếu đề yêu cầu kết quả cá nhân, thêm owner lấy từ session và find(id,owner); không lấy owner từ form. Bản Servlet có session trong [phần trước](../web-servlet/README.md).
- Bài n², mã UUID, giao diện HTML, HTTP server JDK, chọn worker luân phiên và các con số giới hạn đều do tôi chọn để minh họa. Không cần thuộc chúng nếu đề cho sẵn module tương ứng.
- BO giữ tối đa100 bản ghi job trong RAM (gồm cả việc đã xong), không còn bộ đếm4 việc. Đây không phải giới hạn concurrency; chưa có queue/xóa job cũ: đủ100 bản ghi thì báo503. Nếu đề hỏi hàng đợi, thay cách tạo thread bằng pool có bounded queue như [JobService](../03_hang_doi_worker_jobId/JobService.java), còn thân công việc vẫn chứa đoạn TCP gửi/nhận trực tiếp.
- Worker được chọn mà không kết nối được/không trả kết quả đúng hạn →FAILED. Không tự chuyển sang worker khác vì timeout không chứng minh việc chưa được thực hiện; với thao tác ghi dữ liệu, retry cần requestId/idempotency.
- TCP client đọc timeout240000ms (4 phút); Model demo sleep3s, có thể thay thành khoảng3 phút để minh họa. Việc này dành cho **kết nối BO–worker**, không bắt request browser chờ3 phút.
- setSoTimeout áp dụng mỗi lần đọc socket; không tự hủy Model.solve. Worker có thể vẫn chạy nếu BO đã timeout. Chưa có cancel hay deadline xuyên toàn hệ thống.
- Thread/worker không làm thuật toán nặng tự nhanh lên. Chuyển sang máy khác giúp phân tải; tổng tài nguyên và thuật toán vẫn quyết định thời gian xử lý.
- Kho job mất khi WebMain tắt. Muốn sống qua restart cần DB/kho bền vững và cơ chế nhận lại việc; đề không hỏi thì không cần triển khai thêm.

## 10. Hướng dẫn chạy nếu muốn — tôi không chạy các lệnh này

### Mô phỏng trên một máy

Mở PowerShell tại gốc repo:

```powershell
$src = '05_he_thong_MVC/08_mvc_tcp_worker'
New-Item -ItemType Directory -Force 'build/mvc-tcp-worker' | Out-Null
javac -encoding UTF-8 --release 17 -d build/mvc-tcp-worker "$src/*.java"
```

Terminal1 chạy worker:

```powershell
java -cp build/mvc-tcp-worker WorkerServer 6001
```

Terminal2 chạy Web Server:

```powershell
java -cp build/mvc-tcp-worker WebMain localhost:6001
```

Mở http://localhost:8080, nhập12. Trang trả mã công việc/trạng thái rồi tự hỏi lại; dự kiến khoảng3s sau thấy144. Đây là **kết quả mong đợi**, chưa phải kết quả đã kiểm thử.

Muốn thêm worker: terminal3 chạy `WorkerServer 6002`; khởi động WebMain với `localhost:6001 localhost:6002`. Không cần thêm worker để học code chính.

### Triển khai hai máy trong LAN

- Máy worker biên dịch cùng source và chạy `WorkerServer 6001`.
- Máy web chạy `WebMain 192.168.1.20:6001`, thay bằng IP thật của worker.
- Browser trên máy web mở localhost:8080; browser máy khác mở IP-máy-web:8080.
- Cổng TCP6001 phải truy cập được từ máy web. Địa chỉ IP trong tài liệu chỉ là ví dụ.
- Dừng từng chương trình bằng Ctrl+C. Source không tự mở chương trình chạy nền khi bạn chỉ đọc file.
