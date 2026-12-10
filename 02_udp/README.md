# UDP — học phần nào trước, phần nào do tôi bổ sung?

> **Nguồn và phạm vi:** Bản ôn do tôi biên soạn, đối chiếu khung buổi 9 và chia ảnh buổi 11. Ưu tiên 01–02; các biến thể không mặc định là phạm vi thi. [Bảng nguồn toàn repo](../NGUON_VA_PHAN_BO_SUNG.md).

**01–02 là khung cần thuộc trước.** Các mục 03–06 là ví dụ/bảng ôn tôi biên soạn thêm, không phải bốn bài chép nguyên văn của thầy. Không có căn cứ để nói mọi phần mở rộng đều sẽ ra thi.

| Mục | Học gì? | Đối chiếu nguồn | Ưu tiên trong 1 ngày |
|---|---|---|---|
| [01](01_gui_nhan_co_ban/README.md) | Gửi một chuỗi, Server nhận | Khung gửi/nhận có trong buổi 9; source repo là bản viết lại | Cần thuộc |
| [02](02_request_response/README.md) | Server in hoa và trả lời | Có nhánh in hoa/phản hồi trong file NhanUDP buổi 9 được cung cấp | Cần thuộc |
| [03](03_nhieu_client_va_trang_thai/README.md) | Nhiều Client: so sánh một Thread và mỗi gói một Thread | Ví dụ tôi thêm; cùng Client và giao thức bài 02 | Hiểu receive ở main, xử lý/send trong run |
| [04](04_timeout_gui_lai/README.md) | Timeout và thử tối đa 3 lần | Cách xử lý tôi thêm từ tính chất có thể mất gói | Đọc thêm sau 02 |
| [05](05_danh_so_chia_ghep_goi/README.md) | Chia/ghép một frame | Buổi 11 có chia ảnh; header và demo ở đây do tôi viết lại | Ôn khi học màn hình UDP |
| [06](06_chuyen_TCP_sang_UDP_va_nguoc_lai/README.md) | Bảng chuyển khung TCP ↔ UDP | Tổng hợp của tôi | Đọc để hiểu, không học code riêng |

Đã bỏ khỏi bản học nhanh: đăng ký HELLO, Map phiên hết hạn, giới hạn phiên, UUID, cache phản hồi và deadline lồng nhau. Đây là lựa chọn mở rộng trước đó của tôi, không phải yêu cầu chung của UDP.

Các file buổi học là tài liệu bạn cung cấp; tôi không khẳng định mọi dòng trong đó đều do thầy tự viết. Các source trong repo là bản biên soạn để ôn, cần phân biệt với nguyên văn tài liệu lớp.

Đọc thêm [TCP và UDP khác nhau ở đâu](TCP_VA_UDP_KHAC_NHAU.md). Ưu tiên vững bài 02, quay sang MVC–Thread–TCP Worker, rồi mới học chia/ghép ảnh nếu còn thời gian.
