# Đoán chuỗi TCP — bám đề 05/2025

**Nguồn:** source tôi viết theo yêu cầu đề bạn cung cấp, không phải source thầy/đáp án chính thức. [Nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

## Cặp source cần học

[Server.java](Server.java) · [Client.java cơ bản](Client.java) · [ClientGoiY.java có gợi ý](ClientGoiY.java) · [Code viết tay bản ngắn](CODE_TAY.md).

Server giữ một chuỗi bí mật dài30, chỉ gồm A–Z/a–z cho mỗi kết nối. Client nhập chuỗi, gửi, nhận `>`, `<`, `Khong dung dinh dang` hoặc `Chuc mung vi da doan dung`. Thắng thì hai bên kết thúc phiên. Không tự hạn chế mọi chuỗi nhập phải dài30: đề chỉ quy định x dài30, y chỉ cần là alphabet.

**Đọc Client.java trước:** bản nhập/gửi/nhận ngắn như mẫu bạn đưa, không có thuật toán gợi ý. Server xử lý ngay trong Thread ở main; đã bỏ lớp XuLy/constructor riêng. Giữ dis/dos và try(s), không tạo Socket client=s chỉ để đổi tên.

**ClientGoiY.java** giữ phần nhập tay kèm gợi ý: Enter dùng gợi ý; nhập khác gửi đúng chuỗi bạn nhập. Đề yêu cầu có gợi ý mới đạt điểm tối đa, nên Client cơ bản không được coi là đã đủ phần đó. Hai Client dùng cùng Server, chọn một bản để đọc/chạy.

## Học theo 2 mức

1. Thuộc mạng trước: Socket → dis/dos → vòng nhập → writeUTF/flush → readUTF → thắng thì break. Nếu chỉ viết phần này thì chưa có điểm tối đa cho phần gợi ý theo đề.
2. Đọc thêm ClientGoiY.java: tìm từng ký tự bằng tìm kiếm nhị phân trên52 chữ cái; không cần BigInteger, cơ số52 hay lớp helper. Thuật toán do tôi chọn để đáp ứng phần gợi ý, không phải cú pháp mạng bắt buộc.

### Gợi ý chỉ cần nhớ 4 biến

- `prefix`: phần đầu chuỗi bí mật đã tìm đúng; ban đầu rỗng.
- `lo`, `hi`: chỉ số0..51 của ký tự đang tìm trong alphabet.
- `mid = (lo + hi + 1) / 2`: lấy giữa phía trên để khoảng2 ký tự vẫn tiến lên.
- `hint`: prefix + ký tự ở mid + các chữ A cho đủ30 ký tự. A là chữ nhỏ nhất của alphabet này.

Khi dùng hint, phản hồi `>` nghĩa hint>x: ký tự đang tìm phải nhỏ hơn mid, nên `hi=mid-1`. Phản hồi `<` nghĩa hint<x: ký tự có thể bằng mid (khác ở phần sau) hoặc lớn hơn, nên **lo=mid, không phải mid+1**. Khi lo==hi, chốt ký tự đó vào prefix rồi tìm vị trí tiếp theo. Đủ30 ký tự thì gợi ý chính là x; gửi lại để nhận câu chúc mừng nếu chưa thắng trước đó.

Nếu nhập chuỗi khác gợi ý, code chỉ cập nhật khi có thể suy ra quan hệ của hint với x: `x < guess <= hint` thì giảm hi; `hint <= guess < x` thì tăng lo. Nếu chưa suy ra thì giữ gợi ý hiện tại. Vì vậy chuỗi nhập tay có thể ngắn/dài hơn30 mà không làm sai miền tìm. Nhấn Enter dùng hint là cách đơn giản nhất để quan sát việc thu hẹp.

Ví dụ alphabet thu nhỏ A/B/C/D: hint bắt đầu bằng C và đệm A. Nếu Server trả `>` thì chữ đầu chỉ còn A/B; nếu `<` thì còn C/D. Lặp lại cho từng vị trí, không dò ngẫu nhiên cả chuỗi30 ký tự.

## Mốc 1 giây

Server không sleep hay dò bí mật, chỉ kiểm tra và so sánh. Client đặt timeout đọc1000ms để không chờ vô hạn sau khi gửi; đây không phải bảo đảm hiệu năng1s dưới mọi tải. Đã bỏ timeout chờ input10s ở Server vì đề không yêu cầu và người dùng có thể cần lâu hơn để nhập.

Cổng TCP của bài vẫn là5000 ở cả Server và hai Client. Ví dụ bạn gửi dùng6000; nếu muốn đổi phải đổi cả hai phía. Cổng không phải thuật toán của đề.

## Câu chuyển UDP

Xem [source UDP cùng bài](../doan_chuoi_udp/README.md). Đề gốc chỉ yêu cầu mô tả, không bắt viết thêm cặp UDP. Không nói “chỉ thay ServerSocket”: còn phải giữ x riêng từng Client bằng IP+cổng và xử lý mất gói.

## Chạy nếu tự muốn — không cần chạy để ôn

```powershell
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi -Main Server
./tools/run.ps1 -Example 07_giai_de_cu/2025/doan_chuoi -Main Client
```

Muốn dùng bản gợi ý thì thay `-Main Client` bằng `-Main ClientGoiY`. Không có kết quả chạy xác nhận trong lần sửa này. Phần gợi ý dài hơn khung Socket vì là thuật toán của bài, không phải do phải thêm framework.
