# Đáp án và checklist

> **Tài liệu biên soạn:** Ví dụ, lịch học, câu luyện và đáp án ở đây do tôi tổng hợp/soạn để ôn; không phải nguyên văn đề thi hay thông báo thầy. [Nguồn và phần bổ sung](../../NGUON_VA_PHAN_BO_SUNG.md).

Điền khuyết:1 ServerSocket/accept;2 writeUTF/flush/readUTF;3 start;4 receive;5 getAddress/getPort;6 b.length;7 readFully;8 0/n;9 202/job.id/queue;10 owner/session;11 kiểm tra/cập nhật/counter++;12 packetId (trong frameId)/seen/deadline.

Đề1 câu1: TCP04 + vòng lặp TCP03 + parse LocalDate/plusDays ngay trong run, catch input sai trảERROR, QUIT không response. ĐổiUDP theo bảng chuyển giao thức, thêm trạng thái khi cần. Tự chấm socket/handler1đ, protocol1đ, ngày hợp lệ1đ, loop/QUIT1đ, timeout/UDP1đ.

Đề1 câu2: mô tả timeout/chiếm thread1đ; sơ đồ queue/worker1đ; submit trả sớm và overload1đ; state/result1đ; session+owner1đ. Source tham chiếu phần05, không join/get đợi hoàn thành.

Đề2 câu1: source màn hìnhTCP; thay lệnh theo đề. Handshake/blacklist1đ, đa client/close1đ, length+readFully1đ, capture cache1đ, UDP/timeout1đ. Chưa có frame có thể trả length0, client chờ rồi hỏi lại nếu quy ước được nêu.

Đề2 câu2: A/B cùng thấy stock1 trước khi trừ →bán2 món; synchronized quanh check/update trong một JVM. DB nhiều server: transaction và UPDATE có điều kiện hoặc row lock, commit đơn/tồn cùng transaction, rollback khi lỗi. Nhận diện1đ, ví dụ1đ, code module1đ, nhiều server1đ, sơ đồ/phân vai1đ.

Checklist chung: imports/tên class đúng; cổng khớp; đúng kiểu+thứ tự; đầu vào sai có response; vòng lặp dừng; close ở đúng luồng; dữ liệu chung được bảo vệ; không bịa deadline/độ tin cậy. Đây là thang tự luyện, không phải đáp án/thang điểm chính thức.
