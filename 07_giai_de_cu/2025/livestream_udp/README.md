# Livestream UDP — bản học ngắn và bản chia gói

**Học [CODE_TAY.md](CODE_TAY.md) trước:** có nguyên Server/Client đã rút gọn, JFrame/JPanel đơn giản. [Server.java](Server.java) · [Client.java](Client.java) · [TCP cùng đề](../livestream_tcp/README.md).

**Nguồn:** biến thể tôi tự viết từ TCP12/2025. Câu2 đề chỉ yêu cầu mô tả chuyển UDP và ưu/nhược, không cần code UDP; không coi source này là đề UDP riêng hay code thầy. [Bảng nguồn](../../../NGUON_VA_PHAN_BO_SUNG.md).

## Bản mặc định: một ảnh nhỏ/một gói

- Chụp/nén cache chung trong một Thread; ảnh thu nhỏ160×90, kiểm tra≤60000byte.
- Blacklist đúng hai IP, Please livestream→OK rồi Get Video→JPEG. Giữ allowed theo IP+cổng để chỉ gửi sau xin phép.
- Client request/response nối tiếp, nhận đúng getLength rồi giải mã/vẽ. Timeout mỗi lần nhận10s.
- Không có header chia gói, TTL30s/giới hạn1000peer hay các lớp KhungHinh/ChupManHinh trong bản mặc định.

Thu nhỏ ảnh là **giả định do tôi chọn để học một gói**, không phải đề bắt giảm chất lượng. Không dùng bản này như cách gửi ảnh nguyên độ phân giải mọi kích thước.60000 cũng không phải MTU; gói vẫn có thể bị phân mảnh IP và mất trên mạng thực tế. Không bỏ giới hạn, không cắt byte JPEG cho vừa gói.

<a id="ban-chia-ghep-anh-tham-khao"></a>
## Bản chia/ghép ảnh tham khảo

Source dài trước đây giữ tại [ServerChiaGoi.java](ServerChiaGoi.java) và [ClientChiaGoi.java](ClientChiaGoi.java), **cổng5556**, không ghép với cặp mặc định5555.

Header20byte: long frameId + int length + int index + int count; payload1000byte. Client ghép theo index, bỏ trùng, đủ mới hiển thị; quá hạn thì bỏ. TTL30s,1000peer, resize640×360, giới hạn2MB/frame là chi tiết bổ sung do tôi chọn, không phải yêu cầu12/2025. Chỉ đọc khi đề bắt module chia/ghép hoặc cần ảnh lớn.

## Câu2: ưu/nhược cần nói

UDP không thiết lập kết nối; có thể bỏ frame thiếu/cũ để ưu tiên độ trễ. Đổi lại không tự đảm bảo đủ/thứ tự/không trùng; ảnh lớn cần chia mảnh và tự ghép. TCP cung cấp luồng byte đúng thứ tự, có thể phải chờ phần thiếu được truyền lại. Không kết luận UDP luôn nhanh hơn TCP.

UDP không có EOF để phát hiện Client tắt ngay. Bản ngắn chưa hết hạn allowed; bản tham khảo dùng TTL. Nếu đề yêu cầu quản lý phiên dài hạn phải bổ sung tương ứng.

## Hướng dẫn chạy nếu tự muốn thử

~~~powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_udp -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/livestream_udp -Main Client
~~~

Chọn ServerChiaGoi/ClientChiaGoi để xem bản5556. Không chạy/biên dịch Java hoặc GUI trong lần sửa này.
