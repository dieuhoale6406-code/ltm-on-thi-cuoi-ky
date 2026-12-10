# 03 — Một Server UDP phục vụ nhiều Client: bản đơn giản

> **Nguồn và phạm vi:** Ví dụ nhiều Client/mỗi Client nhiều lượt do tôi thêm. Không cần Map hay Thread cho mỗi Client trong bài xử lý ngắn này. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Nguồn:** ví dụ tôi biên soạn từ khung gửi/nhận UDP. Không phải code chép nguyên văn của thầy. Bản trước tự thêm HELLO/QUIT, Map, hết hạn và giới hạn phiên; các chi tiết đó đã bỏ khỏi bản học nhanh.

## Chỉ cần hiểu điều gì?

Server **giống bài 02**. Một `DatagramSocket(5555)` có thể nhận gói từ nhiều Client. Sau mỗi lần nhận, `p.getAddress()` và `p.getPort()` cho biết phải trả lời ai. Không có `accept`, không cần tạo một socket hay một Thread cho mỗi Client trong bài xử lý ngắn này.

```text
Client A: cổng tạm A ── "abc" ──> Server:5555 ── "ABC" ──> A
Client B: cổng tạm B ── "xyz" ──> Server:5555 ── "XYZ" ──> B
```

Hai Client cùng IP vẫn được phân biệt bởi cổng nguồn. Server xử lý từng gói tuần tự; nhiều Client không đồng nghĩa xử lý song song.

## Client khác bài 02 ở đâu?

Thêm Scanner và vòng lặp để nhập nhiều lần. Gõ `QUIT` thì Client tự thoát; không gửi QUIT đến Server vì bài này không lưu phiên để xóa. Hết 2 giây chưa nhận được trả lời thì in TIMEOUT và thoát.

Tên thư mục cũ còn chữ `va_trang_thai` để các link không bị hỏng; bản chính hiện không lưu trạng thái. Chỉ cần Map theo IP+cổng nếu đề yêu cầu nhớ riêng dữ liệu như điểm, lượt hoặc vai trò của mỗi Client. Việc đó không bắt buộc trong UDP cơ bản.

## Source và cách chạy nếu muốn

[Server.java](Server.java) · [Client.java](Client.java) · [Code viết tay](CODE_TAY.md).

Tại gốc repo, mở Server rồi mở hai terminal Client bằng lệnh sau (không bắt buộc chạy để ôn):

```powershell
./tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Server
./tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Client
```

Giữ A ở chỗ chờ nhập, sang B nhập `abc`: B nhận `ABC`. Thoát A, Server vẫn phục vụ B.
