# Hai đề 2025 — TCP chính, UDP để đối chiếu

**Nguồn:** yêu cầu TCP và câu hỏi chuyển UDP từ hai đề05/2025,12/2025 bạn cung cấp; mọi source/lời giải ở đây do tôi biên soạn, không phải code/đáp án chính thức của thầy. [Bảng nguồn](../../NGUON_VA_PHAN_BO_SUNG.md).

| Bài | Bản TCP bám đề | Biến thể UDP |
|---|---|---|
| Đoán chuỗi30 ký tự | [TCP: nhập tay + gợi ý](doan_chuoi/README.md) | [UDP: giữ x riêng từng Client](doan_chuoi_udp/README.md) |
| Livestream | [TCP: blacklist, chụp chung, timeout](livestream_tcp/README.md) | [UDP: cùng handshake, chia/ghép ảnh](livestream_udp/README.md) |

**Hai đề đều hỏi chuyển UDP bằng mô tả, không bắt code UDP.** Các thư mục UDP mới là bản tôi bổ sung theo yêu cầu ôn biến thể của bạn; không khẳng định đó là đề UDP riêng thầy đã ra.

## Đoán chuỗi: học đúng tương tác đề

Server tạo x dài30 chữ cái, giữ nguyên qua các lượt của một Client. Client nhập y, gửi, đọc phản hồi; sai định dạng vẫn để Server báo. `>` nghĩa y>x, `<` nghĩa y<x. Thắng thì kết thúc.

Client hiện **có nhập bàn phím**: Enter dùng gợi ý, nhập khác gửi đúng chuỗi nhập. Gợi ý tìm từng ký tự bằng String và chỉ số lo/hi/mid, không cần BigInteger; mạng vẫn chỉ Socket/dis/dos hoặc DatagramSocket/Packet. Không còn bản tự gửi liên tục làm Client chính.

Đề đòi phản hồi Server không quá1s: Server chỉ kiểm tra/so sánh, Client read timeout1000ms để giới hạn chờ; timeout này không tự bảo đảm tốc độ Server. Không đặt giới hạn10s cho người dùng nhập bàn phím ở Server nữa.

## Livestream: giữ nguyên từ khóa đề khi chuyển

TCP/UDP trong thư mục2025 cùng dùng Please livestream → OK, Get Video → ảnh. UDP2024 dùng Xin phep xem livestream/Dong y/Nhan hinh anh theo đề2024; không trộn Client/Server khác bộ.

## Câu hệ thống của đề tháng5

Đề này yêu cầu queue, kết quả theo account và tối đa10 dòng trích từ project đã làm. Học [luồng MVC–Worker](../../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md), nhưng khi trả lời đúng đề phải thêm [queue](../../05_he_thong_MVC/03_hang_doi_worker_jobId/README.md) và [session/owner](../../05_he_thong_MVC/05_session_phan_quyen_ket_qua/README.md). Tên thành viên, đóng góp và code project thực tế xem [khung trình bày](../MAU_TRINH_BAY_PROJECT.md); không bịa từ demo n².

## Có phải mọi dòng đều cần thuộc?

Không. Thuộc khung gửi/nhận, vòng lặp, điều kiện dừng, trạng thái của từng người và module đề hỏi. Gợi ý là thuật toán thêm để đáp ứng phần điểm tối đa; GUI và ghép ảnh cần nhiều dòng hơn bài chuỗi. Đã giữ main/run và dis/dos thống nhất; không bỏ các bước cần cho yêu cầu đề chỉ để code ngắn hơn.

Không biên dịch/chạy trong lần chỉnh này; chưa có bộ kết quả thực thi để nộp. Các hướng dẫn chạy là tùy chọn.
