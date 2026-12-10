# Luyện truyền file — học bản EOF trước

1. Viết lại vòng int c; while((c=bis.read())!=-1) bos.write(c); ở hai phía.
2. Chỉ ra server đọc file/ghi socket, client đọc socket/ghi file.
3. Bỏ bos.write(-1). Giải thích vì sao nó ghi byte255 thay vì tạo EOF.
4. Giải thích nếu server flush nhưng chưa đóng đầu gửi thì client còn chờ gì.
5. Sau khi hiểu, so [bản độ dài](ban_do_dai/README.md): vì sao cần N, left và ghi đúng n byte vừa nhận?

Khi tự thử, so nội dung/hash nguồn và đích; chỉ thấy PDF mở được chưa đủ kết luận file giống hệt. Tôi không chạy thử/biên dịch theo yêu cầu học source.
