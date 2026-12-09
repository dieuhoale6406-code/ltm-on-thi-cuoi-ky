# Hàm xử lý: đổi bài, giữ khung mạng

| File | Phải nhớ | Ví dụ |
|---|---|---|
| Chuoi.java | alphabet, đảo chuỗi, in hoa | `Chuoi.solve("abc")` → ABC |
| NgayThang.java | parse STRICT, cộng 7 ngày | 25/11/2021 → 02/12/2021 |
| SoNguyenTo.java | n<2 sai; i<=n/i | 1 sai, 2 đúng, 49 sai |
| UCLN.java | Euclid | gcd(14,9)=1 |
| LuyThuaModulo.java | nhân bằng long, lũy thừa nhanh | 3^6 mod14=1 |
| TimKiem_va_GoiY.java | tìm nhị phân chuỗi cố định 30 ký tự | học sau, P3 |
| FramePackets.java | header, chỉ số gói, bỏ trùng | helper UDP ảnh |
| CaroRoom/CaroConnection | trạng thái phòng, protocol console | helper caro |
| ScreenFrames/ScreenView | producer chụp chung và Graphics | helper màn hình |

Ngày tháng dùng `dd/MM/uuuu`, `ResolverStyle.STRICT` và regex đúng độ rộng. Năm `uuuu` tránh vấn đề year-of-era khi strict parse. Regex một mình chưa đủ kiểm tra ngày có thật; 31/02/2024 phải bị từ chối.

Đề 2022 không nói rõ chuỗi phản hồi cho mọi nhánh sai; lời giải chọn trả thông báo lỗi hoặc “Ngay binh thuong” để client luôn có phản hồi. Ghi giả định này khi làm bài.

Miền số học helper là số không âm, n <= 10^9. Tích phần dư phải dùng long. `valid` trong bài 2023 kiểm tra đúng điều kiện lũy thừa, kể cả m không cùng nguyên tố với n; `primitiveRoot` là cách tìm một nghiệm đủ điều kiện. Không học thuộc phần số học trước khung socket.
