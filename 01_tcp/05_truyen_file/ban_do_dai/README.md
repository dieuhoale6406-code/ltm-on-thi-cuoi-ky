# Bản bổ sung: long độ dài + đúng N byte

> **Nguồn và phạm vi:** Bản mở rộng tôi thêm: gửi long độ dài rồi nhận đủ N byte. Bổ trợ; không trộn với bản EOF ở thư mục cha. [Bảng nguồn toàn repo](../../../NGUON_VA_PHAN_BO_SUNG.md).

Đây là bản trước của bài truyền file, giữ để đối chiếu. Học [bản EOF đơn giản](../README.md) trước. Server.java gửi writeLong(fileSize), sau đó gửi đúng số byte; Client.java đọc long rồi vòng remaining đọc đủ. Buffer4096 giúp giảm số lần gọi read/write so với từng byte.

Ưu điểm của framing độ dài: phát hiện EOF trước N, nhận biết ranh giới file mà không phải đợi đóng kết nối; có thể mở rộng truyền nhiều file trên một socket. Bản source này vẫn đóng sau một file, chưa triển khai nhiều file.

Server cần args đường dẫn file; client nhận args đường dẫn đích tùy chọn. Chạy tools/run.ps1 với Example 01_tcp/05_truyen_file/ban_do_dai. Không trộn hai phía của bản này với bản EOF.
