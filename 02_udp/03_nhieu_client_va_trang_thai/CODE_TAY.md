# Khung viết tay: Phiên ứng dụng trên UDP

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Map theo IP+port. HELLO đăng ký → OK; yêu cầu chưa đăng ký → DENY; QUIT → xóa phiên. Expire sau 60s, giới hạn 1000 phiên. Không có kết nối TCP dù ứng dụng gọi là phiên.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
