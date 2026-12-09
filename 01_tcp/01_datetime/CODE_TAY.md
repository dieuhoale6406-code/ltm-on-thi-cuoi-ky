# Khung viết tay: DateTime: server gửi trước

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Server accept → gửi thời gian → đóng. Client kết nối → đọc → đóng. Không thêm một lệnh đọc request ở server vì client bài này không gửi request.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
