# Mẫu trả lời câu hệ thống — phải thuộc
“Gọi solve đồng bộ làm thread request chờ lâu; client/proxy có thể timeout và nhiều request có thể làm cạn tài nguyên. Tôi đưa việc vào hàng đợi có giới hạn, trả jobId ngay. Worker xử lý và lưu trạng thái/kết quả. Client dùng request khác hỏi theo jobId; server kiểm tra người sở hữu. Đầy hàng đợi thì báo bận.”

Đoạn 10 dòng dưới là phần thân Controller, giả định có service khởi tạo một lần và owner lấy từ session; phần queue/worker ở JobService. Không chép riêng đoạn này rồi nói đó là toàn bộ hệ thống.
```java
String owner = (String) request.getSession(false).getAttribute("user");
String input = request.getParameter("input");
if (input == null) { response.sendError(400); return; }
try {
    JobService.Job job = service.submit(owner, input);
    response.setStatus(202);
    response.getWriter().print(job.id);
} catch (java.util.concurrent.RejectedExecutionException e) {
    response.sendError(503);
}
```
Trước đoạn trích phải có kiểm tra session/user khác null; giới hạn input và kiểm tra quyền khi lấy kết quả nằm ở module đầy đủ. Trong Servlet thực tế dùng Jobs.Job và jobs.submit như source web-servlet.

Nếu được yêu cầu code worker, viết `job.state="RUNNING"; try {job.result=solve(input); job.state="DONE";} catch(Exception e){job.state="FAILED";}` trong Runnable. Nếu được hỏi status, lấy job theo id + owner, trả state/result, không gọi solve lần nữa.
