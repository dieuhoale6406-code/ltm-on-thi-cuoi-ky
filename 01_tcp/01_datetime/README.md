# DateTime: server gửi trước — P1

> **Nguồn và phạm vi:** Bản viết lại theo ý tưởng DateTime trong code buổi 3 được cung cấp. Khung TCP cơ bản; cách đóng socket/cổng demo là lựa chọn biên soạn. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng và điều cần hiểu
Server accept → gửi thời gian → đóng. Client kết nối → đọc → đóng. Không thêm một lệnh đọc request ở server vì client bài này không gửi request.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/01_datetime -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/01_datetime -Main Client
```

## Tự kiểm tra
Mở server, chạy client hai lần: mỗi lần có một dòng thời gian. Đổi port client để quan sát lỗi kết nối.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
