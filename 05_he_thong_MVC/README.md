# MVC — học nguyên module ngắn nhất theo đúng đề

Mở **[24 đề khuyết nguyên module](luyen-dien-module.html)**. Ô viết trống cả method/lớp/JSP; tự viết chữ ký, Thread, socket và catch nếu chúng thuộc module bị thiếu. Không còn mức điền2–4 dòng có khung sẵn.

**Bản đầy đủ đã rút gọn:** [CODE_GIAY.md](08_mvc_tcp_worker/CODE_GIAY.md). BO đã đổi thành extends Thread + queue theo tài liệu bạn gửi: submit7dòng chỉ enqueue, run20dòng tự làm TCP và bắt lỗi. Không còn cap100/nextWorker/Thread mới theo từng POST. Servlet POST redirect sang GET. Ba ý thầy vẫn giữ: Worker tiếp tục sống, tác vụ lớn ngoài HTTP request, View hỏi định kỳ rồi dừng.

## Còn một ngày: học theo thứ tự

1. **01–05:** POST, BO.run lấy queue/gửi TCP, nguyên WorkerServer, GET status, nguyên JSP. Đây là một hệ thống xuyên suốt cần thuộc.
2. **08–10:** đổi protocol sang UTF id/inputKey/resultKey như bộ5 đề luyện.
3. **18–20:** Worker queue không chết khi file lỗi, upload không chờ chuyển đổi, status theo đúng chủ.
4. Còn thời gian: 06–07,11–17,21–24 để luyện tách module, giới hạn tải, listener, tên file và DAO.

## 24 bài gồm những gì?

| Nhóm | Số bài | Trọng tâm |
|---|---|---|
| I: 01–05 | 5 | MVC–Thread–TCP Worker đúng3 ý thầy |
| II: 06–12 | 7 | Local Thread; TCP Client; UTF; chọn Worker; pool/queue giới hạn |
| III: 13–24 | 12 | PDF không đè file; BO; listener;3 Worker; upload; owner; JSP;3 method DAO |

**Nguồn rõ theo từng bài:** code và cách chuyển thành bài khuyết do tôi soạn. Dạng request lâu tham khảo câu hệ thống đề cũ; UTF từ bộ5 đề Word; PDF từ ThucHanh_Code_DeTrong. Không coi đây là24 đề chính thức. File thực hành gốc được giữ nguyên.

**Khởi tạo:** BO(host,port).start một lần ở tầng app. BO nền dùng chung queue; WorkerServer là tiến trình máy con. Không new BO/start trong mỗi POST.

**Hai loại Worker:** bài02–03 gửi TCP sang tiến trình máy con. PDF dùng3 thread lấy việc từ queue trong Web; nếu đề bắt tách máy phải thêm module mạng.

Trang HTML mở offline, lưu nháp riêng và có nút lưu JSON, bốc bài, in đề giấu đáp án. Checklist là tự kiểm, không chấm Java tự động. Nháp hai chế độ cũ không bị xóa. Không cần Java/Tomcat/server để mở trang.

## Tài liệu tra cứu

- [24 đề + đáp án dạng văn bản](DE_KHUYET_MODULE.md).
- [Các module đáp án tách riêng](dap-an-module/README.md); .java.txt là nguyên method, đặt vào lớp đề cho.
- [Source và hướng dẫn IDE](08_mvc_tcp_worker/README.md).
- [MVC trong5 đề Word](THEO_5_DE_LUYEN.md).
- [Đối chiếu hợp đồng khi đề thay đổi](../06_thiet_ke_va_code_module/VI_DU_HAI_KIEU_DE.md).
