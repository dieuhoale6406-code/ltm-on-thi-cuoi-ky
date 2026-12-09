# Khung viết tay: Truyền file nhị phân

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Giao thức long độ dài + đúng N byte. Vòng lặp đọc mỗi lần tối đa min(buffer.length,remaining). Ghi đúng n byte vừa đọc; trừ remaining. File nguồn phải ổn định khi truyền.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
