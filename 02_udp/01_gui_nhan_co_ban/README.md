# Một datagram một chiều — P1

> **Nguồn và phạm vi:** Bản viết lại theo khung gửi/nhận ở file buổi 9 được cung cấp. Học chính. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng và điều cần hiểu
Client không cần cổng cố định: hệ điều hành cấp port tạm. Server receive vào packet mới, decode đúng length. Không có ServerSocket, accept hay DataInputStream.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/01_gui_nhan_co_ban -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/01_gui_nhan_co_ban -Main Client
```

## Tự kiểm tra
Server in Xin chào; client kết thúc ngay, không đợi ACK.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
