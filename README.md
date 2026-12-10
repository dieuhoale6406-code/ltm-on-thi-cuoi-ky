# Cẩm nang Lập trình mạng: ôn trong 1 ngày

> **Nguồn và phạm vi:** Tài liệu và công cụ ôn tập do tôi biên soạn. Không phải nguồn nguyên văn của thầy; lịch học và ưu tiên là đề xuất của tôi. [Bảng nguồn toàn repo](NGUON_VA_PHAN_BO_SUNG.md).

**MVC: [24 đề khuyết nguyên module](05_he_thong_MVC/luyen-dien-module.html)** — viết cả hàm/lớp/JSP; code chính nay dùng BO Thread + queue, submit7dòng/run20dòng; không còn cap100 và chọn luân phiên. Ưu tiên01–05 trong một ngày. Có biến thể UTF, hàng đợi/upload/DAO theo bài thực hành; không cần chạy Java.

**Hai đề2025 đã có TCP và biến thể UDP:** [mở bảng chọn bài](07_giai_de_cu/2025/README.md). Client đoán chuỗi cơ bản ngắn, bản gợi ý ở ClientGoiY.java; livestream TCP có GUI JPanel tối giản.

**Đã rà nguồn toàn repo:** [phần nào do tôi thêm, phần nào bám tài liệu](NGUON_VA_PHAN_BO_SUNG.md). **MVC học một mạch:** [bài luyện module ngắn](05_he_thong_MVC/luyen-dien-module.html); [code giấy đầy đủ để tra](05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md).

**UDP đã rút gọn:** [nguồn từng mục và thứ tự học](02_udp/README.md). Mục 03–06 là bài/bảng ôn biên soạn thêm; ưu tiên thuộc 01–02 trước.

**Bổ sung theo5 đề luyện:** [đánh giá và thứ tự học](07_giai_de_cu/DANH_GIA_5_DE_LUYEN_MOI.md) · [caro/màn hình: bản ngắn cần thuộc](04_ung_dung_trong_buoi_hoc/00_BAN_NGAN_CAN_THUOC.md) · [TCP khác UDP ở đâu?](02_udp/TCP_VA_UDP_KHAC_NHAU.md).


**Tìm phần cần học:** [MVC: học file nào?](05_he_thong_MVC/README.md) · [Thiết kế↔code là gì?](06_thiet_ke_va_code_module/README.md) · [Đề cũ có phải thi giấy?](07_giai_de_cu/HINH_THUC_THI_VA_UU_TIEN.md).


**Quy ước gọn thống nhất:** dùng dis/dos; đọc rồi in/gửi một lần thì gộp trực tiếp, chỉ giữ biến để kiểm tra/tái sử dụng hoặc giữ đúng thứ tự xử lý. [Xem quy ước](QUY_UOC_CODE.md).


**Mới: [HTML đục lỗ từ dễ đến khó](duc-lo.html)** — 40 bài, 212 ô, 5 mức, phủ TCP/UDP, MVC, BO mở thread gửi TCP Worker, luồng xử lý, deployment và thiết kế module. Có chấm từng ô, gợi ý, đáp án và lưu tiến độ. [Cách sử dụng](HUONG_DAN_DUC_LO.md).

**Bản đơn giản:** TCP/UDP xử lý trực tiếp trong main; nhiều client trong run; không cần solve/Chuoi/NgayThang. Xem [cách học](CACH_HOC_BAN_DON_GIAN.md).


**Mở [on-luyen.html](on-luyen.html) bằng trình duyệt ngay.** Trang chạy offline, không cần cài thư viện. Làm chẩn đoán trước, học các mục còn yếu, rồi viết lại code trên giấy. [Lộ trình 1 ngày](LO_TRINH_ON_TAP.md) là điểm bắt đầu khi đọc tài liệu.

**Câu hệ thống MVC theo lời dặn mới:** [Ôn đúng trọng tâm](05_he_thong_MVC/ON_THEO_DUNG_LOI_THAY.md) · [Code đầy đủ BO mở thread + TCP Worker, kèm luồng/deployment](05_he_thong_MVC/08_mvc_tcp_worker/README.md) · [Code viết tay](05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md).

## Chỉ nhớ 6 khung trước
1. TCP: `ServerSocket → accept → stream → đọc → xử lý → ghi → đóng`.
2. Nhiều client: `accept` ở luồng chính, mỗi socket có một handler chạy bằng `start()`.
3. UDP: `DatagramSocket → DatagramPacket → receive → getLength → send về IP/port nguồn`.
4. Truyền byte TCP: ghi độ dài trước; nhận bằng `readFully` hoặc vòng lặp đọc đủ.
5. Tác vụ lâu: controller nhận việc, trả `jobId`; queue/worker xử lý; client hỏi trạng thái.
6. Dữ liệu dùng chung: khóa vùng kiểm tra + cập nhật; không chỉ khóa từng thao tác riêng.

## Chạy source
Cần JDK 17 trở lên. Mỗi bài là một chương trình độc lập, có thể có cùng tên `Server`/`Client`: **không biên dịch toàn repo cùng một lúc**.

Mở PowerShell tại thư mục repo, terminal thứ nhất:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Server
```
Terminal thứ hai:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Client
```
Script biên dịch bài được chọn. TCP/UDP cơ bản tự chứa code, không cần lớp helper. TCP dùng cổng 5000, UDP và màn hình dùng 5555, caro dùng 4567, HTTP demo dùng 8080. Dừng bài cũ bằng Ctrl+C trước khi chạy bài cùng cổng. Cả hai phía mặc định chạy trên máy này (`localhost`). Muốn chạy hai máy, sửa host ở client và cho phép cổng server qua firewall trong LAN.

Không dùng script? Bài cơ bản biên dịch ngay tại thư mục bài:
```powershell
cd 01_tcp/01_datetime
javac -encoding UTF-8 --release 17 Server.java Client.java
java Server
# Terminal khác trong cùng thư mục: java Client
```

## Tìm nhanh
| Cần học | Mở |
|---|---|
| Học gấp | [Lộ trình](LO_TRINH_ON_TAP.md), [6 khung code](09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md) |
| TCP, UDP | [TCP](01_tcp/README.md), [UDP](02_udp/README.md) |
| Hàm xử lý theo đề | [Xử lý trực tiếp theo đề](07_giai_de_cu/README.md) |
| Caro, chia sẻ màn hình | [Ứng dụng](04_ung_dung_trong_buoi_hoc/README.md) |
| Câu hệ thống | [MVC và worker](05_he_thong_MVC/README.md) |
| Đề cho thiết kế/code module | [Thiết kế ↔ code](06_thiet_ke_va_code_module/README.md) |
| Đề cũ, bài luyện | [Giải đề](07_giai_de_cu/README.md), [Luyện code giấy](08_luyen_code_giay/README.md) |
| Kiểm tra độ phủ | [Ma trận](MA_TRAN_BAO_PHU.md) |

## Quy ước học
- **P1**: phải học trong ngày; **P2**: vận dụng khi đã nhớ khung; **P3**: bài khó/đọc sau.
- Code viết tay bỏ phần giao diện khi đề không hỏi; giữ imports, giao thức, điều kiện dừng, đóng tài nguyên. Không bỏ các điều kiện quyết định tính đúng.
- `CODE_TAY.md` ghi rõ khi là đoạn trích, phần nào cần đặt vào lớp/hàm; không đánh đồng snippet với chương trình độc lập.
- Bản chạy được vẫn là ví dụ học tập: dữ liệu job/phòng ở RAM, mất khi tắt server. Giới hạn cụ thể nằm trong từng bài.
- Script `tools/check.py` là tùy chọn, không cần chạy để học. Bản sửa main/run chưa biên dịch/chạy thử theo yêu cầu; xem [KIEM_THU.md](KIEM_THU.md).

## Nguồn và phạm vi
Đối chiếu bảng code lớp “2415 Lập trình mạng”, tab “Nội dung” (buổi 2–12), code Java trong workspace, đề được cung cấp từ 2021–2025 và slide môn học. Bám thông báo hiện tại: **thi code giấy TCP/UDP + câu hệ thống**. Quy định được dùng tài liệu trong đề cũ không thay thế quy định thi hiện tại.

Nguồn lớp: https://docs.google.com/spreadsheets/d/1Qt1hapk9emsJdzYrRnJmDIl8tfy1vrefBWuziEiIWzM/edit#gid=1891413578

Repo chứa lời giải và tài liệu tự biên soạn, không kèm bản đề/bài làm sinh viên hay danh sách lớp. Đây là bộ ôn theo nguồn đã cung cấp, không phải cam kết dự đoán mọi câu thi mới.
