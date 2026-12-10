# Đề 2023: số học và trao đổi nhiều lượt — P3

> **Nguồn và phạm vi:** Lời giải tôi viết theo bài số học trong đề 2023; thuật toán và kiểm tra do tôi chọn. P3: không học thuộc ngày cuối. BAD_INPUT/NO_SOLUTION/SEARCH_TIMEOUT là mở rộng do tôi thêm, không phải protocol nguyên văn đề. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Source Server/Client ở thư mục này. Client mặc định n=14; có thể truyền8 để quan sát trường hợp không có nghiệm. `n==1` là thông điệp kết thúc; hai phía giới hạn10 lượt. read timeout client1s; server dành khoảng800ms tìm ứng viên để còn thời gian I/O, nhưng không bảo đảm deadline cứng dưới mọi máy/tải.

Đề đòi phi(n) giá trị m^1 mod n ... m^phi(n) mod n đôi một khác nhau. Không duyệt n tới10^9 hoặc dùng Math.pow(double) rồi modulo. Dùng phân tích thừa số, phi và BigInteger.modPow có sẵn, viết trực tiếp tại main/run.

**Lưu ý đề:** không phải n nào cũng có m đáp ứng. Ví dụ n=8, phi=4: m lẻ có chu kỳ tối đa2; m chẵn đi vào0 hoặc chu kỳ quá ngắn, không tạo4 giá trị khác nhau. Vì vậy không thể bảo đảm giải mọi n ngẫu nhiên trong[2,10^9]. Server demo báo NO_SOLUTION khi n không có căn nguyên thủy; đây là **mở rộng protocol** để demo kết thúc, không phải đáp án nguyên văn yêu cầu chỉ gửi số.

Với gcd(m,n)=1, kiểm tra m là căn nguyên thủy: với mọi prime q chia phi(n), phải có m^(phi/q) mod n !=1. Có căn nguyên thủy khi n=2,4,p^k,2p^k với p nguyên tố lẻ. Server tìm nghiệm theo hướng này.

Điều kiện nguyên tố cùng nhau không được tự thêm vào kiểm tra client: n=6,m=2 cho2,4 vẫn khác nhau! Đoạn kiểm tra trong Client.main xử lý cả phần không khả nghịch: tách prime-power chia m và phần cùng nguyên tố, tính đoạn chuyển tiếp và bậc modulo phần còn lại. Đây là phần toán nâng cao, không cần thuộc trong ngày cuối; đọc đoạn xử lý ngay trong Client.main.

Chuyển UDP cần peer/sessionId, requestId, đếm lượt theo phiên và retry hữu hạn. Câu hệ thống dùng mẫu queue/worker. Ưu tiên học các phần socket trước phần số học này.
