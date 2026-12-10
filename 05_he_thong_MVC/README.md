# Hệ thống MVC và tác vụ lâu — P1

**Cập nhật theo lời dặn “BO mở thread, TCP Client gửi sang máy con Worker”: đọc [Ôn theo đúng lời thầy](ON_THEO_DUNG_LOI_THAY.md) → [ví dụ đầy đủ MVC + TCP Worker](08_mvc_tcp_worker/README.md) → [bản code giấy](08_mvc_tcp_worker/CODE_GIAY.md).** Đây là nhánh ưu tiên cho câu hệ thống; các phần dưới bổ trợ queue, session và Servlet.

Học theo thứ tự 01 → 02 → 03 → 04 → 07; sau đó đọc session và đồng thời. [Demo Java thuần](03_hang_doi_worker_jobId/Demo.java) không cần cài server web. [HTTP demo](04_kiem_tra_tien_do_lay_ket_qua/Server.java) chạy JDK. [Servlet/JSP](web-servlet/README.md) là bản gắn vào môn học.

Luồng: Browser → Controller → Service/Model → Queue → Worker → lưu kết quả. Controller trả jobId sớm. Browser gửi request khác hỏi status/result, server kiểm tra chủ sở hữu. Model không nên ghi HTML; View không nên tự chạy công việc vài phút.

**Phải giải thích được:** tách thread nhưng controller vẫn join/get chờ kết quả thì request vẫn có thể timeout. Servlet async giữ response mở cũng không bảo đảm thoát mọi timeout của proxy/client. Với công việc dài, trả mã công việc và tra cứu bằng request mới là mẫu chính ở đây.
