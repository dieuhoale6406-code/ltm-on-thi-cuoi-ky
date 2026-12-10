# Phần06: cách làm câu “thiết kế ↔ code một module”

> **Nguồn và phạm vi:** Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. [Bảng nguồn toàn repo](../NGUON_VA_PHAN_BO_SUNG.md).

**Đây là kiểu ra đề, không phải công nghệ mới.** Vẫn dùng TCP/UDP/MVC từ01,02,05. Đọc trước [một ví dụ qua hai kiểu đề](VI_DU_HAI_KIEU_DE.md).

## A. Cho yêu cầu/thiết kế → yêu cầu code một module

Ví dụ: “Website có tác vụ chạy3 phút; dùng TCP Worker. Vẽ hệ thống và code BO gửi việc.” Bạn vẽ Controller → BO → TCP Worker → Model; viết submit tạo Job/enqueue/trả sớm, run của BO Thread lấy queue/gửi TCP/lưu kết quả. BO start một lần lúc bật app. Không cần viết cả website nếu chỉ hỏi module BO. Source chính là [BO.java](../05_he_thong_MVC/08_mvc_tcp_worker/BO.java).

## B. Cho code → yêu cầu suy ra thiết kế

Code có BO extends Thread/start một lần, queue.add/take, Socket(workerIP,port), map jobs và return job: chỉ ra BO chạy nền, là TCP Client tới WorkerServer, lưu kết quả theo id và trả sớm. Vẽ luồng/deployment từ những dấu hiệu đó; không tự suy có Redis/DB.

## Thứ tự học

| Mục | Cần làm được |
|---|---|
| [01: đề → sơ đồ](01_tu_de_bai_den_so_do/README.md) | Liệt kê tác nhân, module, dữ liệu và mũi tên |
| [02: sơ đồ → code](02_tu_so_do_den_code/README.md) | Nêu input/output/giả định, viết phần được hỏi |
| [03: code → thiết kế](03_doc_code_suy_ra_thiet_ke/README.md) | Nhận ra accept, Thread, Socket, state/map thuộc vai trò nào |
| [04: tìm lỗi](04_tim_loi_va_cai_tien/README.md) | Nêu tình huống lỗi và code sửa đúng chỗ |
| [05: biến thể](05_bai_mau_tong_hop/README.md) | Upload/đặt hàng/phân quyền, đọc sau khi chắc MVC |

**Ngày cuối:** làm ví dụ MVC hai kiểu đề trước. UploadModule.java và OrderModule.java là biến thể; không bắt buộc học thuộc mọi hệ thống. Thư mục05 học một kiến trúc, thư mục06 luyện nhận đề và chọn đúng module trong kiến trúc đó.
