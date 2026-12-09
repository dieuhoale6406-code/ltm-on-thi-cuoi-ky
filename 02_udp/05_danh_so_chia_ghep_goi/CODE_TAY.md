# Khung viết tay: Chia/gộp frame, sai thứ tự và trùng

Học [6 khung chuẩn](../../09_tra_cuu_nhanh/CAC_KHUNG_CODE_CAN_THUOC.md), rồi đối chiếu [Server](Server.java) và [Client](Client.java) của bài này.

Điểm riêng bắt buộc giữ: Header 20 byte: frameId, độ dài frame, partIndex, partCount. Mỗi payload tối đa 1000 byte. Ghép theo index, đánh dấu seen để không đếm trùng. Chỉ công bố frame đủ, bỏ frame thiếu sau deadline.

Mục tiêu: tự viết lại phần giao tiếp từ giấy trắng; không cần chép println chẩn đoán. Không bỏ close, điều kiện dừng, độ dài hoặc timeout nếu đề yêu cầu. Các helper được giải thích ở [hàm dùng chung](../../03_ham_xu_ly_dung_chung/README.md).
