# Đối chiếu hình thức thi và ưu tiên cho code giấy

**Bộ mới được bổ sung sau lần kiểm11 tệp:** [5 đề luyện](DANH_GIA_5_DE_LUYEN_MOI.md) ghi rõ “đề thi thử / tự luận viết tay”, phù hợp luyện giấy. Không phải bằng chứng là đề thi chính thức đã ra; kết luận về11 tệp cũ bên dưới giữ nguyên phạm vi.


## Kết luận trong phạm vi tài liệu đã cung cấp

Đã đọc phần chỉ dẫn của11 tệp gốc thuộc2021–2025 (kể cả các bản cùng đề nhưng khác bài làm). **Chưa có tệp nào xác nhận là đề thi viết code trên giấy.** Các tệp đều có hướng dẫn làm trên tệp, lưu PDF và nộp qua MSTeam; có vị trí dán code/kết quả thực thi.

“Hình thức thi: Tự luận có giám sát” không đủ để kết luận “code giấy”. Phải đọc cả hướng dẫn làm/nộp bài. Không có bằng chứng trong bộ này không có nghĩa các năm đó chưa từng thi giấy ở lớp/đợt khác.

## Bảng kiểm theo nhóm đề

| Nhóm nguồn trong Final exam | Số tệp | Dấu hiệu trong đề gốc | Xác nhận code giấy? |
|---|---:|---|---|
| 11/2021, DT |1|Làm trực tiếp trên tệp; lưu MSSV_HọTên.pdf, nộp MSTeam; dán code|Không|
| 12/2022, đề2 DT |1|Làm trên tệp/PDF/MSTeam; dán code và kết quả thực thi|Không|
| 12/2023, đề2 DT (2 bản) + KHDL (1 bản) |3|Cả3 bản đều yêu cầu tệp/PDF/MSTeam; code và kết quả chạy|Không|
| 05/2024, đề1 Nhật |1|Tệp/PDF/MSTeam; code và kết quả livestream|Không|
| 12/2024, đề2 DT (PDF + DOCX) |2|Tệp/PDF/MSTeam; dán code/kết quả thực thi|Không|
| 05/2025, đề1 Nhật |1|Tệp/PDF/MSTeam; dán code/kết quả thực thi|Không|
| 12/2025, DT (đề + bài làm) |2|Tệp/PDF/MSTeam; yêu cầu thực thi; cho tài liệu có sẵn trên máy tính|Không|

Nguồn gốc là11 tệp trong thư mục Final exam do người học cung cấp. PDF: phần chỉ dẫn ở trang2 sau trang bìa; DOCX: phần đầu đề. Báo cáo chỉ ghi quy định/nhóm đề, không đưa bài làm hoặc thông tin sinh viên lên repo.

Ví dụ câu chỉ dẫn trong đề: “Sinh viên làm bài trực tiếp trên tệp này”, rồi yêu cầu lưu PDF và nộp qua MSTeam. Đề12/2025 còn nêu được dùng tài liệu có sẵn trên máy tính. Đây là bằng chứng về cách làm/nộp trong các bản đang có, không phải cơ sở để áp quy định cũ cho lần thi hiện tại.

## Vậy nên ưu tiên ôn gì?

**Căn cứ chính là lời dặn hiện tại: code giấy TCP/UDP + câu hệ thống MVC/BO/Worker hoặc thiết kế↔module.** Không chọn một năm chỉ vì thấy ghi “tự luận”.

| Ưu tiên | Nguồn để học | Phần nên lấy |
|---|---|---|
|1|[Đề thử1 tự biên soạn](../08_luyen_code_giay/De_thi_thu/DE_1.md)|Luyện viết trên giấy theo2 phần hiện tại; **không phải đề cũ chính thức**|
|1|[MVC code giấy](../05_he_thong_MVC/08_mvc_tcp_worker/CODE_GIAY.md)|Controller trả sớm, BO thread TCP, Worker, luồng/deployment|
|1|[2021](2021/README.md), [2022](2022/README.md)|Khung TCP/UDP cơ bản, nghiệp vụ ngày tháng/nguyên tố, nhiều client|
|2|Các câu hệ thống ở2021/2023/2024/05-2025|Ý tưởng request lâu và đoạn code ngắn; vẫn không gán nhãn thi giấy|
|3|[2024](2024/README.md), [2025](2025/README.md)|Lấy ý handshake/timeout/cache và chuyển giao thức; GUI livestream đọc sau|
|3|[2023](2023/README.md)|Bài toán số học khó, không làm nó lấn thời gian học khung mạng|

Mức ưu tiên là khuyến nghị ôn theo nội dung trong nguồn và lời dặn hiện tại, không khẳng định đề năm nào sẽ ra lại. Những câu chỉ hỏi đóng góp project phải trả lời theo project thật của bạn.
