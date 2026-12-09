# Livestream UDP
Handshake: “Xin phep xem livestream” → “Dong y”. Sau đó gửi “Nhan hinh anh”; server chỉ gửi khi peer đã đăng ký. Demo lưu IP+port để hai client cùng máy không bị nhập làm một; đề yêu cầu lưu riêng IP thì nêu sự khác biệt này. Phiên hết hạn sau 30s không request; không phải cơ chế xác thực danh tính an toàn.

Ảnh nhỏ JPEG 640×360 từ producer chung, chia bằng FramePackets. Client ghép theo frameId + packetId, bỏ trùng và frame cũ, chỉ vẽ frame đầy đủ. Không có frame hoàn chỉnh trong 10s thì kết thúc. Frame thiếu bỏ để giữ độ trễ thấp, không gửi lại mọi gói ảnh. `CHUNK=1000` là lựa chọn demo để hạn chế IP fragmentation ở mạng thông thường, không phải bảo đảm mọi MTU.

Các ca thử: chưa xin phép không có ảnh; đủ gói có ảnh; đảo/trùng gói dùng demo UDP bài05; thiếu gói giữ ảnh trước rồi chờ frame tiếp; server tắt sẽ timeout. Một receive timeout ngắn 100ms giúp client gửi yêu cầu frame kế tiếp, còn deadline 10s quyết định kết thúc.

Giới hạn: xử lý gửi một batch tuần tự, chưa là media server chịu tải. frameId tăng trong một lần chạy server; restart cần tạo lại client. Ảnh không vượt giới hạn 2MB của assembler.
