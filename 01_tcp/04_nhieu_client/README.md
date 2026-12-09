# Mỗi kết nối một handler — P1

## Luồng và điều cần hiểu
accept ở luồng chính; truyền socket mới vào Handler; start tạo luồng mới. Handler chịu trách nhiệm đóng socket. Mỗi client có input/output riêng; không đặt stream của một client thành static.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/04_nhieu_client -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/04_nhieu_client -Main Client
```

## Tự kiểm tra
Mở đồng thời hai client. Client lỗi không làm server ngừng. Có read timeout 10 giây. Mô hình thread/client không phải thiết kế chịu tải vô hạn.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
