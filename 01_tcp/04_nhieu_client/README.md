# Nhiều client giữ phiên cùng lúc — P1

> **Nguồn và phạm vi:** Ví dụ Thread cho nhiều Client tôi biên soạn theo dạng bài nhiều Client. Học main accept và Handler.run; các log theo dõi là minh họa. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng và điều cần hiểu

main của server luôn accept; mỗi kết nối tạo một Handler. Trong Handler.run có vòng lặp nhận → xử lý → trả lời. Client cũng có vòng lặp nhập → gửi → đọc, nên giữ kết nối đến QUIT hoặc khi bị đóng. Mỗi client có dis/dos riêng, không đặt stream của một client thành static.

Thread server không điều khiển vòng đời client. Bản cũ trao đổi một lượt vẫn phục vụ nhiều client, nhưng phiên quá ngắn nên khó quan sát handler cùng tồn tại. Bản này giữ phiên để minh họa rõ. Không đặt read timeout10s để client đang chờ nhập không tự bị ngắt.

## Code và chạy

[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:

```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/04_nhieu_client -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/04_nhieu_client -Main Client
```

## Tự kiểm tra

Mở server và hai terminal client A/B. Để A kết nối rồi chưa nhập; B vẫn gửi và nhận được kết quả. Gửi ở cả hai nhiều lần. QUIT ở A chỉ đóng A; B vẫn tiếp tục. Server in log mỗi kết nối và khi handler kết thúc. Đây là kịch bản mong đợi để bạn tự thử, chưa chạy xác nhận.

Client không cần tạo thread riêng vì vẫn trao đổi theo lượt request/response. Muốn hai bên chủ động chat bất kỳ lúc nào, xem bài07. Thread/client là mẫu học cơ bản, chưa giới hạn tải cho hệ thống lớn.

## Viết tay

Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
