# 03 — Nhiều Client UDP: một Thread và nhiều Thread

> **Nguồn và phạm vi:** Hai ví dụ do tôi biên soạn; bản nhiều Thread bổ sung theo yêu cầu của bạn, không phải code nguyên văn thầy. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Nguồn:** ví dụ tôi biên soạn từ khung gửi/nhận UDP. Không phải code chép nguyên văn của thầy. Bản trước tự thêm HELLO/QUIT, Map, hết hạn và giới hạn phiên; các chi tiết đó đã bỏ khỏi bản học nhanh.

## 1. Chọn bản để đọc

| File | Cách xử lý |
|---|---|
| [Server.java](Server.java) | Một Thread nhận → xử lý → trả lời, rồi mới nhận gói tiếp theo |
| [ServerNhieuThread.java](ServerNhieuThread.java) | Main nhận gói; mỗi gói giao một Thread xử lý/trả lời |
| [Client.java](Client.java) | Dùng chung cho cả hai Server, không cần sửa |

Hai Server dùng cùng cổng5555 và cùng giao thức. Nếu tự chạy thì chọn một Server, không chạy cả hai cùng lúc.

## 2. Bản một Thread

Server **giống bài 02**. Một `DatagramSocket(5555)` có thể nhận gói từ nhiều Client. Sau mỗi lần nhận, `p.getAddress()` và `p.getPort()` cho biết phải trả lời ai. Không có `accept`, không cần tạo một socket hay một Thread cho mỗi Client trong bài xử lý ngắn này.

```text
Client A: cổng tạm A ── "abc" ──> Server:5555 ── "ABC" ──> A
Client B: cổng tạm B ── "xyz" ──> Server:5555 ── "XYZ" ──> B
```

Hai Client cùng IP vẫn được phân biệt bởi cổng nguồn. Server xử lý từng gói tuần tự; nhiều Client không đồng nghĩa xử lý song song.

## 3. Bản nhiều Thread khác đúng chỗ nào?

```java
socket.receive(p); // Main chờ nhận một gói.
new Thread() {
    public void run() {
        // Xử lý p và send trả về người đã gửi p.
    }
}.start(); // Main có thể quay lại receive ngay.
```

Đoạn đổi chữ hoa và gửi phản hồi vẫn như bản một Thread, chỉ chuyển vào run. `Thread.sleep(1000)` giả lập việc mất1 giây; nếu chỉ in hoa thì bỏ dòng này. Đây không phải yêu cầu của UDP hoặc của đề.

| Một Thread | Nhiều Thread |
|---|---|
| Yêu cầu B phải chờ xử lý A xong | Có thể xử lý B trong lúc A đang làm |
| Nếu xử lý lâu, gói mới nằm chờ ở bộ đệm; đầy thì có thể mất | Main tiếp tục nhận, việc xử lý nằm ở các Thread khác |
| Ít code, dễ đọc | Thêm khung new Thread/run/start |
| Xử lý tuần tự | Thứ tự trả lời có thể khác thứ tự nhận |

Giả sử **cùng một công việc mất1 giây** và A/B/C gửi gần cùng lúc: một Thread có thể trả lần lượt khoảng1/2/3 giây; nhiều Thread có thể trả cùng khoảng1 giây nếu đủ tài nguyên. Đây là minh họa luồng, không phải kết quả đo. Thread không tự làm thuật toán tính toán nặng nhanh hơn.

### Ba điều cần nhớ để viết đúng

1. **Một Thread cho mỗi gói/yêu cầu, không cố định theo Client.** A gửi3 gói có thể tạo3 Thread. UDP không có accept hay kết nối riêng như TCP.
2. **Tạo p và byte[] mới trong mỗi vòng nhận** như source. Sau start, không dùng lại buffer của p cho lần nhận khác, vì Thread cũ còn đang xử lý nó. p và socket được dùng trong thread mà không gán lại biến nên không cần alias.
3. **Main quản lý DatagramSocket dùng chung.** Thread phụ chỉ xử lý/send; không close socket đó khi xong một gói, vì các Client khác còn cần Server.

Chỉ mở một luồng nhận. Nhiều yêu cầu thực tế có thể dùng pool giới hạn số Thread; bản ôn này giữ new Thread đơn giản đúng yêu cầu của bạn.

## 4. Client khác bài 02 ở đâu?

Thêm Scanner và vòng lặp để nhập nhiều lần. Gõ `QUIT` thì Client tự thoát; không gửi QUIT đến Server vì bài này không lưu phiên để xóa. Hết 2 giây chưa nhận được trả lời thì in TIMEOUT và thoát.

Tên thư mục cũ còn chữ `va_trang_thai` để các link không bị hỏng; bản chính hiện không lưu trạng thái. Chỉ cần Map theo IP+cổng nếu đề yêu cầu nhớ riêng dữ liệu như điểm, lượt hoặc vai trò của mỗi Client. Việc đó không bắt buộc trong UDP cơ bản.

## 5. Source và cách chạy nếu muốn — không cần chạy để ôn

[Một Thread](Server.java) · [Nhiều Thread](ServerNhieuThread.java) · [Client dùng chung](Client.java) · [Code viết tay](CODE_TAY.md).

Tại gốc repo, mở Server rồi mở hai terminal Client bằng lệnh sau (không bắt buộc chạy để ôn):

```powershell
./tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Server
./tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Client
```

Giữ A ở chỗ chờ nhập, sang B nhập `abc`: B nhận `ABC`. Thoát A, Server vẫn phục vụ B.

Muốn chọn bản nhiều Thread, thay lệnh Server bằng:

```powershell
./tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main ServerNhieuThread
```

Client vẫn dùng lệnh cũ. Lần bổ sung này chỉ viết/rà source, không biên dịch hoặc chạy chương trình.
