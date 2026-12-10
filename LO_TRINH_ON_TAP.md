# Lộ trình 1 ngày: 8 giờ học tập trung, có nghỉ

> **Tài liệu biên soạn:** Ví dụ, lịch học, câu luyện và đáp án ở đây do tôi tổng hợp/soạn để ôn; không phải nguyên văn đề thi hay thông báo thầy. [Nguồn và phần bổ sung](NGUON_VA_PHAN_BO_SUNG.md).

**Bản đơn giản:** TCP/UDP xử lý trực tiếp trong main; nhiều client trong run; không cần solve/Chuoi/NgayThang. Xem [cách học](CACH_HOC_BAN_DON_GIAN.md).


Cập nhật phần MVC: dùng [ví dụ BO mở thread gửi TCP sang Worker](05_he_thong_MVC/08_mvc_tcp_worker/README.md) làm bài chính trong80 phút dành cho hệ thống. Đọc [cách ôn theo lời thầy](05_he_thong_MVC/ON_THEO_DUNG_LOI_THAY.md); queue/session là phần bổ trợ, không học lại thành nhiều hệ thống rời.

Nếu còn ít hơn 8 giờ: ưu tiên các hàng P1; dành thời gian tự viết, không chỉ đọc.

| Thời lượng | Việc làm | Đạt khi nào |
|---|---|---|
| 20 phút | Mở HTML, chẩn đoán 12–20 câu | Biết 3 chủ đề yếu nhất |
| 70 phút P1 | TCP bài 02, 03, 04 | Tự viết server nhiều client và client; giải thích `start()` |
| 50 phút P1 | UDP bài 01, 02; chuyển TCP ↔ UDP | Tự viết request/response, trả đúng port, UTF-8 đúng byte |
| 30 phút P1 | Đọc đủ byte, file TCP, timeout | Viết vòng lặp nhận đủ; phân biệt EOF và timeout |
| 80 phút P1 | MVC08: BO mở Thread, TCP Worker, jobId và request mới hỏi kết quả | Vẽ luồng và viết câu trả lời 10 dòng |
| 40 phút P2 | Ngày tháng, chuỗi, số nguyên tố | Đổi đoạn xử lý ngay sau khi nhận dữ liệu, giữ khung mạng |
| 50 phút P2 | Livestream TCP và UDP | Giải thích cache chung, frameId, packetId, bỏ frame thiếu |
| 30 phút P2 | Caro, phòng, khóa dữ liệu | Viết kiểm tra quyền/lượt/ô trống trong một vùng khóa |
| 60 phút | Làm đề thử 1 trên giấy, không xem đáp án | Hoàn thành đủ hai phần |
| 30 phút | Chấm checklist, làm lại câu sai trong HTML | Viết lại được chỗ vừa sai |
| 20 phút | Đọc bảng lỗi, nhắc lại 6 khung | Kể được luồng mà không nhìn tài liệu |

Tổng 480 phút học. Sau mỗi 45–60 phút nghỉ 5–10 phút, ăn và ngủ đủ trước khi thi. P3 (toán modulo 2023, tối ưu nâng cao) chỉ đọc nếu P1 đã vững.

## Cách học một mẫu trong 15 phút
1. Đọc luồng giao tiếp trong 2 phút.
2. Đọc code và nói mục đích từng dòng trong 4 phút.
3. Che code, viết lại trong 6 phút.
4. So checklist trong 3 phút; khoanh lỗi và viết lại chính đoạn đó.

## Khi bị bí trong phòng thi
Viết trước: cổng/host, loại socket, thông điệp request/response, thứ tự gửi nhận, vòng lặp và điều kiện dừng. Viết nhận → xử lý → gửi ngay trong main (hoặc run nếu nhiều client); xử lý chưa xong thì ghi rõ phần giả định. Với câu hệ thống, vẽ Controller → BO mở Thread → TCP Worker → lưu kết quả và client → status; sau đó code đúng module được hỏi.
