# UDP request/response — P1

## Luồng và điều cần hiểu
Server reply về p.getAddress() và p.getPort(). Byte UTF-8 dùng data.length. Client connect UDP chỉ lọc peer; receive có timeout 2s. Mẫu không tự gửi lại.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/02_request_response -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/02_request_response -Main Client
```

## Tự kiểm tra
abc → ABC; tiếng Việt không bị cắt. Nếu server không trả lời → TIMEOUT. Tránh kết luận mỗi request sẽ luôn nhận được response.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
