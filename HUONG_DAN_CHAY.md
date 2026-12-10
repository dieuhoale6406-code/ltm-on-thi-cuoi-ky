# Chạy nhanh — không cần build cả repo

**Quy ước gọn thống nhất:** dùng dis/dos; đọc rồi in/gửi một lần thì gộp trực tiếp, chỉ giữ biến để kiểm tra/tái sử dụng hoặc giữ đúng thứ tự xử lý. [Xem quy ước](QUY_UOC_CODE.md).


**Bản đơn giản:** TCP/UDP xử lý trực tiếp trong main; nhiều client trong run; không cần solve/Chuoi/NgayThang. Xem [cách học](CACH_HOC_BAN_DON_GIAN.md).


## Ôn ngay
Nhấp đúp **on-luyen.html**. Không cần server, Java hoặc internet. Bấm “Chẩn đoán20 câu” hoặc xem “Tổng quan & chỗ hổng”. Tiến độ và code nháp lưu trong trình duyệt hiện tại. Cửa sổ riêng tư/chặn lưu trữ có thể không giữ tiến độ; dùng nút xuất nếu cần.

## Đọc source để viết tay
Mở README.md → LO_TRINH_ON_TAP.md → 09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md. Các bài Server.java/Client.java là độc lập; code trùng tên lớp ở các thư mục khác nhau là có chủ ý.

## Muốn chạy một bài Java
Cần JDK17+ (kiểm tra bằng java -version và javac -version). Mở PowerShell tại gốc repo. Terminal1:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Server
```
Terminal2:
```powershell
powershell -ExecutionPolicy Bypass -File tools/run.ps1 -Example 01_tcp/02_gui_chuoi_nhan_ket_qua -Main Client
```
Đổi Example thành thư mục bài muốn chạy. Dừng server cũ bằng Ctrl+C trước khi chạy bài cùng cổng. Đọc README của bài để biết tham số. Demo Job dùng Main Demo; màn hình cần desktop thật. Bản Servlet/JSP có hướng dẫn riêng trong 05_he_thong_MVC/web-servlet/README.md.

Ví dụ truyền file: biên dịch/chạy server bằng PowerShell:
```powershell
./tools/run.ps1 -Example 01_tcp/05_truyen_file -Main Server -ProgramArgs 'C:\duong-dan\anh.jpg'
```
Client mặc định ghi received-file.bin ở thư mục bạn chạy lệnh; để chọn file đích, truyền -ProgramArgs 'received-anh.jpg'. Không truyền file nguồn/đích cùng tên.


Bài TCP05 hiện mặc định dùng EOF: một file rồi đóng kết nối, không cần truyền độ dài. Server mặc định đọc LTM_all.pdf trong workspace, client mặc định ghi received-file.bin; vẫn có thể truyền ProgramArgs để chọn file khác. Bản trước có long độ dài chuyển vào 01_tcp/05_truyen_file/ban_do_dai.
