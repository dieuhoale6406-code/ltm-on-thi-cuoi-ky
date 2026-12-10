# Bài thiết kế và code module

> **Nguồn và phạm vi:** Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

1. **Convert file**: UploadController → FileStore → queue → ConvertWorker → result. Code [UploadModule](UploadModule.java); dùng JobService đã có để nối hàng đợi.
2. **Đặt hàng**: Controller kiểm tra đăng nhập → OrderService kiểm tra/trừ tồn kho → repository lưu đơn. [OrderModule](OrderModule.java) là mô phỏng trong một JVM. Hệ thống DB dùng transaction hoặc UPDATE ... WHERE stock>=quantity và kiểm tra số dòng tác động; Java lock không bảo vệ nhiều JVM.
3. **Xem kết quả cá nhân**: StatusController lấy user từ session và gọi find(id,user), 404 nếu sai owner. Code thực ở JobServlet.
4. **Chat nhóm**: handler nhận roomId/text, kiểm tra thành viên, broadcast trong phòng, remove khi lỗi. Tái dùng cách quản lý phòng caro; cần khóa output nếu nhiều thread cùng ghi một stream.
5. **Livestream**: module cache chỉ cần Frame{id,bytes}; producer cập nhật nguyên snapshot; sender lấy snapshot và ghi độ dài/payload. Không chụp màn hình ở paint.

Thang tự chấm mỗi bài: phân vai đúng2đ, luồng đúng2đ, dữ liệu đúng2đ, module code đúng3đ, lỗi/đồng thời1đ. Đây là rubric tự học, không phải thang chấm chính thức.
