# Phiên ứng dụng trên UDP — P2

## Luồng và điều cần hiểu
Map theo IP+port. HELLO đăng ký → OK; yêu cầu chưa đăng ký → DENY; QUIT → xóa phiên. Expire sau 60s, giới hạn 1000 phiên. Không có kết nối TCP dù ứng dụng gọi là phiên.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/03_nhieu_client_va_trang_thai -Main Client
```

## Tự kiểm tra
Client tự gửi test, HELLO, xin chao, QUIT; thấy DENY, OK, XIN CHAO, BYE. Đổi sang client khác vẫn phải đăng ký riêng.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
