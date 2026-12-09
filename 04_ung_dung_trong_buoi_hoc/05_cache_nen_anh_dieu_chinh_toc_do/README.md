# Cache, nén và điều chỉnh tốc độ
Source chính: [ScreenFrames.java](../../03_ham_xu_ly_dung_chung/ScreenFrames.java). Mỗi chu kỳ chụp một lần rồi tạo hai bản JPEG: full và small. Thay vì mỗi request chụp/nén lại, handler chỉ lấy snapshot đã có.

1. Cache chung giảm CPU từ khoảng N lần capture/chu kỳ xuống một lần. Không cache vĩnh viễn: video cần cập nhật định kỳ.
2. Giảm FPS bằng tăng thời gian chờ; giảm độ phân giải bằng resize; giảm chất lượng JPEG nếu cần. JPEG nén mất mát phù hợp ảnh màn hình/video hơn gửi pixel thô trong demo; văn bản có thể mờ. PNG có thể phù hợp khi cần nét và nội dung ít thay đổi; phải đo kích thước thực.
3. Client chậm nên nhận frame mới nhất, bỏ backlog cũ; queue vô hạn làm tăng độ trễ và RAM.
4. Trạng thái, độ dài và payload phải thuộc cùng snapshot. volatile reference đến object bất biến sau công bố đơn giản hơn cập nhật ba biến rời.

[AdaptiveDemo.java](AdaptiveDemo.java) minh họa chọn full/small theo băng thông ước lượng, không tự đo mạng. Nếu code module tự thích nghi: client đo số byte/thời gian, gửi QUALITY LOW/HIGH, server chọn bản cache tương ứng; tránh chụp lại riêng từng client.
