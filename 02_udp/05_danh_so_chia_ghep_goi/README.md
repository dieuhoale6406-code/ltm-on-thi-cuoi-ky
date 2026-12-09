# Chia/gộp frame, sai thứ tự và trùng — P2

## Luồng và điều cần hiểu
Header 20 byte: frameId, độ dài frame, partIndex, partCount. Mỗi payload tối đa 1000 byte. Ghép theo index, đánh dấu seen để không đếm trùng. Chỉ công bố frame đủ, bỏ frame thiếu sau deadline.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/05_danh_so_chia_ghep_goi -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 02_udp/05_danh_so_chia_ghep_goi -Main Client
```

## Tự kiểm tra
Server cố ý gửi ngược và trùng. Client phải in Ghép đúng 3500 byte. Helper giữ một frame mới nhất; frameId tăng đơn điệu trong một phiên server. Restart server cần tạo lại client/assembler.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
