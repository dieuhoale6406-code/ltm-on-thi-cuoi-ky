# 04 — Quá thời gian thì thử gửi lại: đọc sau bài 02

> **Nguồn và phạm vi:** Ví dụ thử gửi lại do tôi thêm, không phải yêu cầu chung của thầy. Bổ trợ: tối đa 3 lần gửi; không dùng UUID/cache. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Nguồn:** ví dụ tôi tự bổ sung để minh họa cách xử lý khả năng mất gói của UDP. UUID, requestId, cache và deadline lồng nhau trong bản trước là phần tôi thêm, không phải yêu cầu mặc định của thầy. Bản này đã bỏ các phần đó.

## Khung cần nhớ

```text
Tối đa 3 lần:
    gửi cùng nội dung
    chờ nhận tối đa 2 giây
    nhận được → in và return
    timeout → chuyển sang lần tiếp theo
Hết 3 lần vẫn chưa nhận → báo thất bại
```

`setSoTimeout(2000)` chỉ đặt thời gian chờ đọc; nó **không tự gửi lại**. Vòng `for` là phần thực hiện gửi lại. `catch` nằm trong vòng lặp để timeout một lần không làm thoát ngay cả chương trình. Tối đa 3 lần gửi tổng cộng, không phải 1 lần đầu + 3 lần gửi lại.

## Phía Server

Vẫn là nhận chuỗi → in hoa → gửi về IP/cổng nguồn như bài 02. Có một tùy chọn `drop-first` để cố tình bỏ gói đầu, giúp minh họa lần thử tiếp theo; bỏ biến và dòng `if (dropFirst)` nếu đề không yêu cầu mô phỏng mất gói.

## Phạm vi bản đơn giản

Client chỉ có một yêu cầu in hoa đang chờ. Server có thể xử lý cùng nội dung nhiều lần; với in hoa điều đó không làm thay đổi dữ liệu lưu trữ. Bản này không ghép nhiều yêu cầu đồng thời và không kiểm tra nguồn phản hồi; giả định chỉ Server trong ví dụ gửi trả. Nếu đề yêu cầu phân biệt nhiều request hoặc tránh thực hiện trùng thao tác trừ tiền/đặt hàng, lúc đó mới thêm mã request và cơ chế chống lặp. UDP vẫn có thể thất bại sau cả 3 lần.

## Source và cách chạy nếu muốn

[Server.java](Server.java) · [Client.java](Client.java) · [Code viết tay](CODE_TAY.md).

```powershell
./tools/run.ps1 -Example 02_udp/04_timeout_gui_lai -Main Server -ProgramArgs 'drop-first'
./tools/run.ps1 -Example 02_udp/04_timeout_gui_lai -Main Client
```

Theo source: lần đầu TIMEOUT, lần sau có thể nhận `XIN CHAO` nếu gói đến được. Chạy Server không có `drop-first` thì phản hồi ngay mỗi gói nhận được.
