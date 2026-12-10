# Tham khảo thêm — không phải phần cần học thuộc

**Các bài TCP/UDP và lời giải đề cũ đã viết xử lý ngay trong main/run, không gọi các helper nghiệp vụ trong thư mục này.** Bạn không cần mở thư mục này khi học khung mạng.

- Chuoi.java là ví dụ main dùng toUpperCase, StringBuilder và matches trực tiếp.
- NgayThang, SoNguyenTo, UCLN, LuyThuaModulo, TimKiem_va_GoiY giữ như tài liệu thuật toán bổ trợ. Khi học đề, đọc đoạn đã đặt ngay trong Server/Client.
- FramePackets, CaroConnection, ScreenFrames, ScreenView là các bản tổ chức dùng chung cũ, chỉ để tham khảo; bản ứng dụng hiện tại đã hiện phần TCP/UDP trực tiếp tại bài.
- CaroRoom của từng bài caro nằm ngay thư mục bài. Lớp này giữ luật chơi và vùng khóa, không che phần giao tiếp mạng.

Tập trung trước: main TCP/UDP, run của handler nhiều client, BO mở thread gửi TCP tới Worker. Không học thuộc các hàm static của thư mục này trong ngày ôn cuối.
