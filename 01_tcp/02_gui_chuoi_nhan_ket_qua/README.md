# Request/response một lần — P1

> **Nguồn và phạm vi:** Ví dụ in hoa tôi biên soạn từ khung TCP gửi/nhận. Học chính: readUTF → xử lý → writeUTF. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

## Luồng và điều cần hiểu
Client writeUTF → flush → readUTF. Server readUTF → xử lý ngay tại chỗ → writeUTF → flush. Hai đầu không cùng bắt đầu bằng read. Đổi đoạn xử lý nằm ngay sau readUTF khi chuyển sang ngày tháng hoặc kiểm tra số.

## Code và chạy
[Server.java](Server.java), [Client.java](Client.java). Từ gốc repo, mở hai terminal:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Server
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Client
```

## Tự kiểm tra
Gửi abc → ABC. Gửi tiếng Việt để kiểm tra chuỗi. Client đóng ngay trước khi đọc: server vẫn tiếp tục accept phiên sau.

## Viết tay
Che code và viết lại theo thứ tự: imports → class/main → socket → stream hoặc packet → vòng lặp → gửi/nhận → close. Xem [bản rút gọn](CODE_TAY.md) và [biến thể](LUYEN_TAP.md).
