# MVC–BO–Thread–TCP Worker: bản ôn do tôi biên soạn

## Nếu IDE báo `Job cannot be resolved to a type`

`Job` là lớp trong [Job.java](Job.java), không phải lớp có sẵn của Java. Tám file Java ở thư mục này phải được IDE nhận là **cùng một project/source folder**. Mục này đã có `.project`, `.classpath` và cấu hình mức Java17 riêng để nhận các lớp; không cần thêm `import java.util.Job` hoặc tự tạo lớp Job trùng.

**VS Code:** mở [MVC-Worker.code-workspace](MVC-Worker.code-workspace) bằng File → Open Workspace from File. Workspace chỉ chứa mục08, bật source root đúng thư mục và đã tắt auto-build. Nếu IDE vẫn giữ marker cũ, dùng Developer: Reload Window để nạp lại project; không cần bấm Run/Build. Không sửa package hoặc đổi tên các lớp để chữa lỗi chưa nhận source path.

**Eclipse:** import Existing Projects into Workspace, chọn thư mục08 này; dùng JDK17 trở lên. Nếu chỉ muốn đọc source, giữ Project → Build Automatically ở trạng thái tắt. Không import tất cả bài TCP/UDP trong repo thành một project duy nhất vì các bài cố ý có lớp trùng tên.

Các file Java thực tế là demo **JDK HTTP**; đoạn Servlet/JSP trong CODE_GIAY là module để học viết giấy, không dán thay nguyên vào Controller implements HttpHandler khi chưa có project Servlet và thư viện tương ứng.

## Bản dễ học hiện tại: BO Thread + queue

**Đã đổi source thật.** [CODE_GIAY.md](CODE_GIAY.md) chứa nguyên Job/BO/Worker và các module Servlet/JSP. [24 bài khuyết module](../luyen-dien-module.html) đã đổi theo, bài02 viết nguyên run.

Tham khảo khung queue ở mục5/Bài8 của [Google Doc bạn gửi](https://docs.google.com/document/d/10QwtqPrYEiVPdWRRfFoLEU92W5gNnV3vAV3yZgqPITI/edit). Source này do tôi biên soạn; n², UUID, RAM/cổng/timeout là lựa chọn minh họa, không phải nguyên văn thầy.

~~~text
App bật: new BO(host,port).start() một lần cho mỗi Worker
POST → BO.submit: tạo Job + jobs.put + queue.add → trả/redirect ngay
BO.run: queue.take → Socket gửi input → nhận kết quả → lưu result rồi DONE
        lỗi một job → FAILED, tiếp tục take job khác
GET id → BO.find → View; PENDING/RUNNING hỏi lại1s, DONE/FAILED dừng
~~~

Không còn nextWorker, cap100 hay Thread mới trong submit. Một BO nền tương ứng một máy Worker; nhiều BO dùng chung static queue/jobs. BO nào rảnh lấy việc tiếp, không chia một job ra nhiều phần và không tự failover.

## Source cần đọc

1. [Job.java](Job.java): Task của ví dụ, có input/id/state/result, constructor chỉ nhận input.
2. [BO.java](BO.java): submit7dòng, run20dòng, find3dòng; đủ Socket/dis/dos/catch.
3. [WorkerServer.java](WorkerServer.java) + [Model.java](Model.java): accept tiếp, nhận long→nghiệp vụ→trả long.
4. [Controller.java](Controller.java) / [View.java](View.java) / [WebMain.java](WebMain.java): adapter JDK HTTP bổ trợ; học Servlet/JSP trong CODE_GIAY để viết giấy.
5. [TCPWorkerClient.java](TCPWorkerClient.java) là main TCP tham khảo; BO không gọi nó.

## Ba ý thầy và deployment

| Yêu cầu | Đáp ứng |
|---|---|
| Worker độc lập sống sau POST | Tiến trình WorkerServer riêng, while accept, mỗi handler tự đóng socket |
| Việc lớn luồng riêng, trả View sớm | BO đã start ở WebMain; submit chỉ enqueue, Controller không chờ TCP |
| View lâu lâu hỏi xong chưa | GET tra id, không submit lại; DONE/FAILED dừng refresh |

~~~text
Máy người dùng --HTTP8080--> Web: Controller/View + BO Thread + queue/jobs RAM
                                          | TCP6001              | TCP6002
                                     Máy Worker1            Máy Worker2
                                     WorkerServer/Model     WorkerServer/Model
~~~

## Giao thức/giới hạn

Một connection/Job: writeLong(input), flush → Worker readLong/solve/writeLong, flush → BO readLong. Không cờ boolean/UTF trong ví dụ này; protocol UTF là biến thể đề khác.

Queue LinkedBlockingQueue và kho Job RAM không có giới hạn/xóa cũ, không bền qua restart. Bản cơ bản chưa owner/DAO/DB. Nếu đề bắt quản lý tải,3 Worker/bounded queue/upload/owner/shutdown thì học đúng module PDF/JobService, không tự coi bản này đã có.

BO read timeout4phút mỗi lần; connect dùng mặc định hệ điều hành, diễn ra trong BO nền. Worker read input10s không giới hạn Model.solve. interrupt dừng BO đang take; không tự hủy Socket đang chờ I/O, không thay thế cleanup production.

## Hướng dẫn chạy nếu tự muốn thử — tôi không chạy

Ở gốc repo, tự biên dịch/chạy nếu cần:

~~~powershell
$src = '05_he_thong_MVC/08_mvc_tcp_worker'
New-Item -ItemType Directory -Force 'build/mvc-tcp-worker' | Out-Null
javac -encoding UTF-8 --release 17 -d build/mvc-tcp-worker "$src/*.java"
# Terminal1:
java -cp build/mvc-tcp-worker WorkerServer 6001
# Terminal2:
java -cp build/mvc-tcp-worker WebMain localhost:6001
~~~

Browser mở localhost:8080. Thêm Worker2: chạy WorkerServer6002 ở terminal khác và truyền WebMain localhost:6001 localhost:6002. Với máy con thật, đổi localhost thành IP máy Worker; mở cổng theo triển khai của bạn.

Nhập12 dự kiến nhận144 sau khoảng3s là kết quả mong đợi, không phải kết quả chạy mới. Không biên dịch/Java/server/browser trong lần sửa này.
