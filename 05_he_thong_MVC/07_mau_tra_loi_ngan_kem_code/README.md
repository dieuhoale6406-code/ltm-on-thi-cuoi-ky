# Mẫu trả lời hệ thống — cùng luồng với bài 08

> **Nguồn và phạm vi:** Mẫu trả lời do tôi biên soạn theo lời dặn, không phải đáp án chính thức. Cùng luồng bài 08; không bắt buộc queue/DB trong mọi bài. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Mẫu do tôi biên soạn theo lời dặn bạn cung cấp, không phải đáp án chính thức.**

“Controller gọi hàm nặng đồng bộ sẽ giữ thread request lâu; người dùng phải chờ, có thể timeout và cạn tài nguyên khi nhiều request. BO đã start một lần lúc bật app; Controller enqueue rồi trả jobId sớm. Nếu tách máy, thread BO đóng vai TCP Client gửi việc đến Worker TCP Server. Worker gọi Model, trả kết quả; BO lưu kết quả/trạng thái. Client gửi request khác hỏi theo jobId.”

## Đoạn Controller cần nhớ

Giả định input đã kiểm tra, BO Thread đã start một lần; submit là static như bản chính:

```java
Job job = BO.submit(n);
response.setStatus(202);
response.getWriter().print(job.id);
```

Phần TCP và chờ kết quả ở **run của thread BO**, không nằm trong Controller. Không gọi join/get ngay sau start. [Code giấy đầy đủ và sơ đồ](../08_mvc_tcp_worker/CODE_GIAY.md).

## Chỉ bổ sung theo đề

- Đăng nhập/quyền: owner từ session, kiểm tra chủ job khi xem kết quả.
- Nhiều người gửi cùng lúc: giới hạn số việc; nếu cần đợi đến lượt thì queue/pool có giới hạn.
- Worker lỗi: FAILED, không tự lặp vô hạn.
- Khôi phục sau restart: lưu vào DB/kho bền vững.

Không bắt buộc phải có queue, DAO, DB hoặc hệ thống đăng nhập trong mọi bài tối ưu MVC. Các demo pool/session ở mục 03–06 là tài liệu bổ trợ của tôi.
