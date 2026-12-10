# Màn hình UDP — các bước hiện trực tiếp

> **Nguồn và phạm vi:** Chia ảnh từ buổi 11 và xin phép xem theo đề 05/2024. Source viết lại; header 20 byte, IP+cổng, TTL30s, cap1000, resize640x360 và deadline do tôi bổ sung. Không phải nguyên văn đề/thầy. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Server.java: main nhận lệnh/kiểm tra peer/chia gói/gửi. ChupManHinh.run chụp chung, resize640×360 và nénJPEG. KhungHinh chỉ giữ id+byte[] để không lẫn frame. Không gọi FramePackets hay ScreenFrames.

Client.java: main tạo GUI/thread; run gửi xin phép, nhận “Dong y”, rồi yêu cầu ảnh, đọc header, ghép theoindex, seen bỏ trùng; paint vẽ ảnh hoàn chỉnh. Header20 byte gồm frameId(long), frameLength(int), index(int), count(int). Payload1000 byte; ByteBuffer là lớp chuẩn Java đọc/ghi số vào mảng, không phải helper tự tạo.

Phiên theo IP+port, expire30s, tối đa1000. Thiếu gói quá1s bỏ frame; không có ảnh hoàn chỉnh10s dừng. FrameId tăng trong một lần chạy server. CHUNK1000 giúp hạn chế fragmentation ở mạng thông thường, không bảo đảm mọi MTU. Chỉ công bố ảnh đủ gói; không vẽ buffer thiếu.

Chạy Server/Client bằng tools/run.ps1. Source ở ngay bài; tham khảo [demo ghép gói trong main](../../02_udp/05_danh_so_chia_ghep_goi/Client.java) trước nếu phần GUI làm khó đọc.
