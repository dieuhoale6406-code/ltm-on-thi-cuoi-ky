# Khung viết tay: Nhiều lượt trên một kết nối

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Tạo socket/stream bên ngoài vòng lặp. QUIT được gửi tới server nhưng không chờ phản hồi; cả hai cùng thoát. Bài này vẫn phục vụ từng phiên tuần tự, muốn nhiều client thì kết hợp bài 04.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
