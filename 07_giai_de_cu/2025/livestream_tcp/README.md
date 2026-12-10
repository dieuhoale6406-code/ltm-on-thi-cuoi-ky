# Livestream TCP — bản ngắn theo mẫu bạn gửi

**Nguồn:** tôi rút source theo mẫu bạn gửi và yêu cầu đề12/2025, không phải code nguyên văn thầy. [Nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

[Server.java](Server.java) · [Client.java](Client.java) · [Code viết tay](CODE_TAY.md).

## Học đúng 3 phần

1. Server: một Thread chụp/nén chung cập nhật img; main accept và kiểm tra blacklist; mỗi Client một Thread đọc lệnh/trả lời.
2. Client: một JFrame/JPanel đơn giản để vẽ ảnh; gửi Please livestream, nhận OK rồi lặp Get Video → length → readFully → hiển thị.
3. Timeout đọc10s ở Client; lỗi/không OK thì đóng Socket và cửa sổ. Thread Server đóng Socket của riêng Client khi đọc/ghi lỗi; ServerSocket vẫn accept người khác.

## Vì sao còn hàm capture?

Hàm này thực sự chụp và nén ảnh, được gọi ở hai chỗ để có ảnh ban đầu và cập nhật liên tục. Nó được cài đặt ngay cuối Server.java, không gọi sang lớp/file dùng chung ở bài khác. Nếu đề cho sẵn hàm trả byte[] ảnh thì dùng hàm đó; nếu chưa cho thì cần phần cài đặt này. Đã bỏ serve(), lớp XuLy và lớp ChupManHinh riêng: phần gửi/nhận nằm ngay trong run ở main.

Server chụp ảnh đầu tiên trước khi mở ServerSocket, nên Client không nhận ảnh null lúc vừa kết nối. Nếu Thread chụp bị lỗi thì img=null; handler đóng phiên thay vì tiếp tục gửi ảnh cũ mãi.

## Logic giữ đúng đề

| Yêu cầu | Source |
|---|---|
| Blacklist tĩnh | static String[]; Arrays.asList(...).contains(IP) |
| Nhiều Client | accept → new Thread; try(s) đóng riêng từng Socket |
| Please livestream → OK | Nhánh if trong vòng đọc lệnh |
| Get Video → byte[] ảnh | Nhánh else if: writeInt(length), write(data) |
| Chụp chung | Một Thread cập nhật volatile img |
| Hiển thị bằng Graphics | JPanel.paintComponent, drawImage |
| Chờ quá10s thì dừng Client | setSoTimeout(10000), catch/finally đóng cửa sổ |

Đọc **một req mỗi vòng** rồi if/else if, không readUTF riêng trong từng điều kiện. Client đúng đề luôn xin phép trước; Server xử lý hai lệnh trong cùng vòng như mẫu bạn gửi. Đây không phải hệ thống xác thực tài khoản; blacklist kiểm tra lúc accept.

`byte[] data = img` phải giữ để độ dài và payload cùng một snapshot, vì Thread chụp có thể đổi img bất kỳ lúc nào. int length + JPEG là framing do bản ôn chọn, đề không chỉ định định dạng khác.

Client kiểm tra n trước khi new byte[n], đọc đủ bằng readFully và kiểm tra ImageIO giải mã được ảnh. GUI chỉ có một panel; invokeLater tạo/cập nhật cửa sổ ở luồng giao diện, đoạn mạng ở Thread riêng nên cửa sổ không bị chặn. `() -> { ... }` là cách viết ngắn của Runnable theo mẫu bạn gửi, không phải hàm helper khác.

Giữ flush sau mỗi nhóm gửi để thống nhất cách viết. Với DataOutputStream trực tiếp trên Socket, thiếu flush không tự động làm mẫu sai; nếu thêm BufferedOutputStream thì flush trước khi chờ phản hồi rất quan trọng.

## Cổng và cách đọc

Cặp này dùng5555 ở cả hai phía. Mẫu bạn gửi dùng6000: đổi cổng thì đổi cả Server lẫn Client. Không cần thêm lớp hay thư viện ngoài JDK.

## Chuyển UDP và chạy nếu muốn

[UDP cùng bài](../livestream_udp/README.md) giữ Please livestream/OK/Get Video; câu UDP của đề chỉ yêu cầu mô tả. Không cần học nguyên GUI UDP để trả lời phần mô tả.

```powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_tcp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_tcp -Main Client
```

Lần sửa này không biên dịch/chạy, không có bộ ảnh/kết quả thực thi xác nhận. Đọc source để học khung trước.
