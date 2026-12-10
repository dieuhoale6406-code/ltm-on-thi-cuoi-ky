# Hai đề 2025 — TCP chính, UDP để đối chiếu

**Nguồn:** yêu cầu TCP và câu hỏi chuyển UDP từ hai đề05/2025,12/2025 bạn cung cấp; mọi source/lời giải ở đây do tôi biên soạn, không phải code/đáp án chính thức của thầy. [Bảng nguồn](../../NGUON_VA_PHAN_BO_SUNG.md).

| Bài | Bản TCP bám đề | Biến thể UDP |
|---|---|---|
| Đoán chuỗi30 ký tự | [TCP cơ bản + ClientGoiY riêng](doan_chuoi/README.md) | [UDP: giữ x riêng từng Client](doan_chuoi_udp/README.md) |
| Livestream | [TCP: blacklist, chụp chung, timeout](livestream_tcp/README.md) | [UDP: bản một gói ngắn + chia gói tham khảo](livestream_udp/README.md) |

**Hai đề đều hỏi chuyển UDP bằng mô tả, không bắt code UDP.** Các thư mục UDP mới là bản tôi bổ sung theo yêu cầu ôn biến thể của bạn; không khẳng định đó là đề UDP riêng thầy đã ra.

## Đoán chuỗi: học đúng tương tác đề

Server tạo x dài30 chữ cái, giữ nguyên qua các lượt của một Client. Client nhập y, gửi, đọc phản hồi; sai định dạng vẫn để Server báo. `>` nghĩa y>x, `<` nghĩa y<x. Thắng thì kết thúc.

**Client.java hiện là bản cơ bản ngắn như mẫu bạn gửi:** nhập → gửi → nhận → thắng thì dừng. **ClientGoiY.java** giữ phần gợi ý tìm từng ký tự, không BigInteger; đọc sau phần mạng. Đề yêu cầu có gợi ý mới đạt điểm tối đa, nên phải học thêm phần đó nếu muốn đủ yêu cầu điểm tối đa. Cả TCP/UDP dùng cùng cách tách bản cơ bản và bản gợi ý.

Đề đòi phản hồi Server không quá1s: Server chỉ kiểm tra/so sánh, Client read timeout1000ms để giới hạn chờ; timeout này không tự bảo đảm tốc độ Server. Không đặt giới hạn10s cho người dùng nhập bàn phím ở Server nữa.

## Livestream: giữ nguyên từ khóa đề khi chuyển

TCP/UDP trong thư mục2025 cùng dùng Please livestream → OK, Get Video → ảnh. UDP2024 dùng Xin phep xem livestream/Dong y/Nhan hinh anh theo đề2024; không trộn Client/Server khác bộ.

## Câu hệ thống của đề tháng5

Đề này yêu cầu queue, kết quả theo account và tối đa10 dòng trích từ project đã làm. Học [luồng MVC–Worker](../../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md), nhưng khi trả lời đúng đề phải thêm [queue](../../05_he_thong_MVC/03_hang_doi_worker_jobId/README.md) và [session/owner](../../05_he_thong_MVC/05_session_phan_quyen_ket_qua/README.md). Tên thành viên, đóng góp và code project thực tế xem [khung trình bày](../MAU_TRINH_BAY_PROJECT.md); không bịa từ demo n².

## Code tay TCP và UDP

Livestream TCP2025 đã bỏ các lớp XuLy/ChupManHinh và helper serve; Thread nhận/xử lý ngay trong main. capture nằm cuối Server để chụp/nén thật. Client chỉ JFrame/JPanel, không cần extends JFrame/implements Runnable. Đoán chuỗi Server cũng bỏ lớp handler riêng. [Code giấy đoán chuỗi](doan_chuoi/CODE_TAY.md) · [Code giấy livestream TCP](livestream_tcp/CODE_TAY.md).

**UDP cũng có bản code tay riêng:** [Đoán chuỗi UDP](doan_chuoi_udp/CODE_TAY.md) · [Livestream UDP](livestream_udp/CODE_TAY.md). Đoán chuỗi giữ Client nhập/gợi ý riêng; livestream mặc định dùng ảnh160×90≤60000byte, một ảnh/một gói. Đây là giả định đơn giản hóa được ghi rõ, không gửi ảnh lớn tùy ý trong một gói. Bản chia/ghép dài giữ riêng ServerChiaGoi/ClientChiaGoi cổng5556 để tra khi đề yêu cầu.

## Có phải mọi dòng đều cần thuộc?

Không. Thuộc khung gửi/nhận, vòng lặp, điều kiện dừng, trạng thái của từng người và module đề hỏi. Gợi ý là thuật toán thêm để đáp ứng phần điểm tối đa; GUI và ghép ảnh cần nhiều dòng hơn bài chuỗi. Đã giữ main/run và dis/dos thống nhất; không bỏ các bước cần cho yêu cầu đề chỉ để code ngắn hơn.

Không biên dịch/chạy trong lần chỉnh này; chưa có bộ kết quả thực thi để nộp. Các hướng dẫn chạy là tùy chọn.
