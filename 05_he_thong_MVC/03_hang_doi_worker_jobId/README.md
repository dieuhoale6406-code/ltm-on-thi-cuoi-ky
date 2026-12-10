# Queue + worker + jobId

> **Nguồn và phạm vi:** Ví dụ pool/queue cùng máy do tôi bổ sung để minh họa quản lý tải. Bổ trợ: không phải TCP Worker máy con. Số 2 worker/10 chỗ/200 job là giả định. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Học chính:** [BO Thread + queue đơn giản](../08_mvc_tcp_worker/CODE_GIAY.md). JobService bên dưới là biến thể có giới hạn tải/owner, không cần thuộc để viết BO cơ bản.

Source: [JobService](JobService.java), [Demo](Demo.java). Chạy `tools/run.ps1 -Example 05_he_thong_MVC/03_hang_doi_worker_jobId -Main Demo`.

Một pool 2 worker, hàng đợi tối đa 10; trạng thái QUEUED → RUNNING → DONE hoặc FAILED. Đầy thì từ chối, bỏ job vừa thêm và controller trả 503. Kho kết quả demo giới hạn 200; khi đầy từ chối việc mới. Bản thật cần chính sách lưu/xóa kết quả và TTL, không tích RAM vô hạn.

Job có id, owner, state và result. result ghi trước DONE; volatile state/result giúp luồng polling thấy cập nhật. Không dùng riêng boolean done vì không diễn tả thất bại. Nghiệp vụ không có side effect trong ví dụ; tác vụ thanh toán cần idempotency/transaction để retry không ghi hai lần.

Tự kiểm: submit trả trước 1.5s; polling thấy đang chạy rồi DONE; user khác không thấy job; queue đầy nhận lỗi. Khi tắt JVM, mọi job RAM mất; shutdown demo có thể bỏ việc còn đợi, không gọi đây là durable queue.
