# Cách đọc bản đơn giản — bám thao tác trong main

> **Tài liệu biên soạn:** Ví dụ, lịch học, câu luyện và đáp án ở đây do tôi tổng hợp/soạn để ôn; không phải nguyên văn đề thi hay thông báo thầy. [Nguồn và phần bổ sung](NGUON_VA_PHAN_BO_SUNG.md).

**Quy ước gọn thống nhất:** dùng dis/dos; đọc rồi in/gửi một lần thì gộp trực tiếp, chỉ giữ biến để kiểm tra/tái sử dụng hoặc giữ đúng thứ tự xử lý. [Xem quy ước](QUY_UOC_CODE.md).


Tôi đã tự thêm hàm solve, lớp Chuoi/NgayThang và wrapper để tái sử dụng ở bản trước. Đó là cách tổ chức do tôi chọn, không phải chứng cứ thầy dạy như vậy. Bản hiện tại bỏ cách vòng qua helper ở các bài mạng.

## 4 quy tắc
1. TCP/UDP cơ bản: toàn bộ nhận → xử lý → gửi trong main. In hoa một lượt dùng `dos.writeUTF(dis.readUTF().toUpperCase());`.
2. Đề yêu cầu nhiều client: main accept, XuLy/Handler extends Thread; xử lý trực tiếp trong run(). Không gọi thêm hàm serve/solve để bọc thao tác một dòng.
3. Bài ngày tháng/nguyên tố: các bước parse và vòng lặp ở ngay server, không phải mở lớp NgayThang/SoNguyenTo mới hiểu được.
4. MVC: giữ Controller/BO/Model đúng đề. BO mở Thread có run(), TCP gửi/nhận viết ngay trong thread. Model.solve còn vì đề đang hỏi một hàm nghiệp vụ lớn, không phải để bọc toUpperCase.

UTF-8, độ dài, flush, close, khóa và điều kiện dừng vẫn giữ khi cần để code đúng. `toUpperCase()` là bản ngắn theo ví dụ lớp, dùng locale mặc định của máy; không cần thuộc Locale.ROOT cho bài này.

## Học theo thứ tự
1. TCP02: đọc Server.java và Client.java.
2. UDP02: đọc Server.java và Client.java.
3. TCP04: chỉ thêm Handler.run để phục vụ nhiều client.
4. MVC08: BO.java và WorkerServer.java.
5. Đề cũ theo dạng. Toán2023 P3 khó do yêu cầu toán của đề, không phải trọng tâm ngày cuối.

Thư mục03 đã xóa vì không còn được bài học sử dụng. Các bài hiện tại tự chứa đoạn xử lý cần học. Caro có CaroRoom.java ngay trong thư mục bài để giữ trạng thái/phối hợp khóa; không cần lớp kết nối CaroConnection bên ngoài. Màn hình cũng có code gửi/nhận/chụp ngay tại bài.
