# Bản bổ sung: long độ dài + buffer từng khối

**Nguồn:** bản mở rộng tôi biên soạn, không phải code nguyên văn thầy. [Nguồn](../../../NGUON_VA_PHAN_BO_SUNG.md).

Học [bản chính write/readFully](../CODE_TAY.md) trước. Bản này dùng writeLong/readLong độ dài rồi vòng remaining/left đọc ghi từng khối4096byte; tránh giữ toàn bộ file trong RAM. Server vẫn đóng sau một file, chưa triển khai nhiều file.

**Không ghép nhầm hai cặp:** thư mục cha dùng int4byte và mảng toàn file; thư mục này dùng long8byte và buffer. Cả hai dùng độ dài để định khung, không dựa EOF làm dấu kết thúc file. EOF trước N là lỗi thiếu dữ liệu.

Source Server.java cần args đường dẫn; Client.java nhận args đường dẫn đích tùy chọn. Nếu tự chạy dùng tools/run.ps1 với Example 01_tcp/05_truyen_file/ban_do_dai. Không chạy hay biên dịch trong lần sửa này.
