# Timeout và dọn kết nối — P1

> **Nguồn và phạm vi:** Ví dụ tôi thêm để minh họa timeout và phản hồi chậm; đề livestream có yêu cầu timeout. HELLO/OK/DENY, sleep và mốc 1s/3s/10s là cấu hình của ví dụ, không phải protocol TCP mặc định. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng và điều cần hiểu
connect timeout 3s khác read timeout 1s trong demo. Truyền delay millisecond cho Server để mô phỏng phản hồi chậm; đề 10s thì đổi setSoTimeout(10000). try-with-resources luôn dọn socket.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/06_timeout_ngat_ket_noi -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/06_timeout_ngat_ket_noi -Main Client
```

## Tự kiểm tra
Server 0 → OK. Server 1500 → client TIMEOUT. Chạy client khi chưa có server → lỗi kết nối. Read timeout không phải giới hạn thời gian chạy solve.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
