# RequestId và gửi lại hữu hạn — P2

## Luồng và điều cần hiểu
Gói id|payload. Mỗi lần retry giữ nguyên id. Server cache phản hồi theo peer+id để không chạy lại nghiệp vụ trong cửa sổ cache; cache giới hạn 1000 entry. Client bỏ response khác id và có deadline mỗi lượt.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/04_timeout_gui_lai -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/04_timeout_gui_lai -Main Client
```

## Tự kiểm tra
Server thêm đối số drop-first: cố tình bỏ phản hồi đầu nhưng đã cache. Client retry và nhận kết quả. Cache bị xóa, restart hoặc đổi port có thể làm request chạy lại: không hứa exactly-once.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
