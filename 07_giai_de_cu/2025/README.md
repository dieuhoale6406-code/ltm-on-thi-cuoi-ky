# Đề 2025: đoán chuỗi và livestream

> **Nguồn và phạm vi:** Lời giải viết lại theo đề đoán chuỗi tháng5/livestream tháng12 năm2025. BigInteger tìm kiếm nhị phân là cách giải tôi chọn; không phải code thầy. Không lược thuật toán rồi gọi là đã giải đầy đủ yêu cầu gợi ý tự động. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Tháng5: [đoán chuỗi](doan_chuoi/Server.java), [Client gợi ý tự động](doan_chuoi/Client.java). Server giữ secret30 ký tự A-Z/a-z riêng cho từng phiên. Input có ký tự khác alphabet →sai định dạng. So `guess.compareTo(secret)`: >0 phản hồi “>”, <0 phản hồi “<”; bằng thì chúc mừng và đóng.

Client có gợi ý bằng tìm kiếm nhị phân trên52^30 chuỗi cùng độ dài. Thứ tự ký tự A..Z rồi a..z khớp String.compareTo ở miền ASCII. BigInteger chứa chỉ số; tối đa khoảng172 lần đoán. “>” nghĩa guess quá lớn nên giảm hi; “<” tăng lo. Không đoán random mãi hoặc đảo chiều dấu. Server vẫn chấp nhận input alphabet độ dài khác30 theo đề; client tự động chọn miền30 vì biết secret dài30.

Server phản hồi nhanh vì chỉ validate và compare, không dò secret. Client read timeout1s; đây không phải bảo đảm deadline cứng mạng/OS. Phần system xử lý lâu dùng câu trả lời10 dòng phần05.

Tháng12: [livestream TCP](livestream_tcp/Server.java) và [Client](livestream_tcp/Client.java). Giữ blacklist, handshake, frame cache dùng chung, ngắt client và timeout10s. Câu UDP yêu cầu mô tả thay đổi cùng ưu/nhược, không cần dựng toàn bộ media stack mới; mẫu đầy đủ UDP ở năm2024.
