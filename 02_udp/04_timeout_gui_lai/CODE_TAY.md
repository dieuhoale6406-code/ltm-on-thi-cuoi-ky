# Khung viết tay: RequestId và gửi lại hữu hạn

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Gói id|payload. Mỗi lần retry giữ nguyên id. Server cache phản hồi theo peer+id để không chạy lại nghiệp vụ trong cửa sổ cache; cache giới hạn 1000 entry. Client bỏ response khác id và có deadline mỗi lượt.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
