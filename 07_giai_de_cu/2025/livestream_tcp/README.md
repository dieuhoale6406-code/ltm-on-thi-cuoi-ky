# Livestream TCP — bám đề 12/2025

**Nguồn:** source tôi biên soạn theo đề bạn cung cấp, không phải code nguyên văn thầy. [Nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

[Server.java](Server.java) · [Client.java](Client.java).

| Yêu cầu đề | Chỗ xử lý |
|---|---|
| Danh sách tĩnh hai IP bị cấm | static List blackList; kiểm tra trước tạo handler |
| Nhiều Client | main accept; mỗi Socket một XuLy.run |
| Please livestream → OK | Đầu handler; sai thì DENY và đóng |
| Get Video → ảnh | int length + byte[] JPEG; Client readInt/readFully |
| Không chụp lại cho từng Client | Một ChupManHinh tạo anhMoi dùng chung |
| Client ngắt bất ngờ | Đọc/ghi lỗi thì thoát handler, try(s) đóng Socket; không lưu danh sách handler |
| Client chờ quá10s thì kết thúc | setSoTimeout(10000), catch/finally đóng cửa sổ |
| Graphics hiển thị ảnh | paint chỉ drawImage; network ở run |

Đã bổ sung danh sách blackList tĩnh đúng cấu trúc đề và log lệnh nhận/ảnh gửi ở Server. Các log là để minh họa trao đổi theo yêu cầu đề, không phải kết quả thực thi đã có.

Đề không chỉ định framing ảnh, nên **int độ dài + JPEG** là lựa chọn của bản ôn. Giữ biến `byte[] anh = Server.anhMoi` để length và payload cùng một snapshot, không đọc lại hai lần khi thread chụp đang thay ảnh.

## Chuyển UDP

[Source UDP cùng từ khóa](../livestream_udp/README.md) có để so sánh. Trong đề gốc câu2 chỉ yêu cầu mô tả và ưu/nhược; học bảng trong README đó là đủ phần chuyển giao thức, không bắt buộc thuộc toàn bộ Client GUI UDP.

## Chạy nếu muốn

```powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_tcp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_tcp -Main Client
```

Source chưa biên dịch/chạy trong lần sửa này. Cần tự mô tả các ca: handshake đúng/sai, IP bị chặn, nhiều Client, ngắt bất ngờ, timeout và ảnh chưa sẵn sàng. Không có ảnh chụp kết quả thực thi xác nhận.
