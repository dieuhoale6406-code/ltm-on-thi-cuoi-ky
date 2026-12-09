# Truyền file nhị phân — P1

## Luồng và điều cần hiểu
Giao thức long độ dài + đúng N byte. Vòng lặp đọc mỗi lần tối đa min(buffer.length,remaining). Ghi đúng n byte vừa đọc; trừ remaining. File nguồn phải ổn định khi truyền.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Client
```

## Tự kiểm tra
Server cần tham số file, client nhận đường dẫn đích tùy chọn. File rỗng có độ dài 0 vẫn đúng. So hash SHA256 nguồn/đích. Mất kết nối giữa file phải báo thiếu dữ liệu.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
