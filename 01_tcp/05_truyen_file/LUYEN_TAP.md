# Luyện truyền file — write/readFully

1. Viết nguyên hai phía: Server đọc file, writeInt(length), write(data), flush; Client readInt, tạo mảng, readFully, ghi file.
2. Giải thích vì sao chỉ một lần read(data) có thể chưa nhận đủ, còn readFully nhận đủ hoặc báo lỗi.
3. Giải thích hai phía phải khớp int/long và thứ tự độ dài→nội dung.
4. File rỗng có length0: mảng rỗng, readFully hoàn thành ngay; Files.write tạo file rỗng.
5. Server đóng trước khi gửi đủ N thì sao? readFully ném EOFException, Files.write phía sau không chạy.
6. File lớn không vừa RAM: đọc thêm bản buffer/long trong ban_do_dai, không dùng readAllBytes cho mọi file.

Khi bạn tự thử về sau, so byte/hash nguồn và đích. Lần sửa này không biên dịch hay chạy Java.
