# TCP/UDP và client/server — P1
Client chủ động gửi yêu cầu; server lắng nghe trên địa chỉ/cổng đã biết. `localhost` là chính máy đang chạy chương trình, không phải máy thầy.

TCP là luồng byte có thứ tự trong một kết nối; không giữ ranh giới từng lần `write`. Một lần gửi có thể cần nhiều lần đọc. Server dùng `ServerSocket`, `accept()` trả một `Socket` giao tiếp riêng; socket lắng nghe tiếp tục phục vụ kết nối mới.

UDP gửi datagram; không đảm bảo đến nơi, không tự sắp xếp hay gửi lại. Server và client đều dùng `DatagramSocket`. Mỗi phản hồi phải dùng địa chỉ và cổng nguồn trong packet vừa nhận. Hai client cùng IP có thể khác port. UDP `connect()` chỉ gắn peer/lọc nguồn, không thực hiện bắt tay và đảm bảo như TCP.

TCP hợp truyền file cần đầy đủ; UDP phù hợp dữ liệu thời gian thực chấp nhận bỏ frame để giảm trễ. Không kết luận UDP luôn nhanh hơn: tùy tải, mất gói và thiết kế ứng dụng.

Tự kiểm: Vì sao `accept()` không phải `readUTF()`? Vì `accept` nhận kết nối, `readUTF` đọc dữ liệu trên kết nối đã có.
