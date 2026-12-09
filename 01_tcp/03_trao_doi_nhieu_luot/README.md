# Nhiều lượt trên một kết nối — P1

## Luồng và điều cần hiểu
Tạo socket/stream bên ngoài vòng lặp. QUIT được gửi tới server nhưng không chờ phản hồi; cả hai cùng thoát. Bài này vẫn phục vụ từng phiên tuần tự, muốn nhiều client thì kết hợp bài 04.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/03_trao_doi_nhieu_luot -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/03_trao_doi_nhieu_luot -Main Client
```

## Tự kiểm tra
Nhập a, b, QUIT → A, B, kết thúc. Tắt client bất ngờ: server bắt EOF, không quay vòng vô hạn.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
