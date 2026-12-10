# Màn hình TCP — code gửi/nhận ngay trong main/run

> **Nguồn và phạm vi:** Chủ đề chụp/cache ảnh từ buổi 7–8; handshake/blacklist theo dạng đề 12/2024 và 12/2025. Source viết lại; framing length+JPEG, khoảng chụp 100ms, giới hạn byte và Swing là lựa chọn triển khai. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Server.java có ba phần trong cùng file: main accept và kiểm tra blacklist; ChupManHinh.run chụp/nén JPEG dùng chung; XuLy.run nhận handshake/lệnh và gửi length+byte. Không gọi ScreenFrames hoặc hàm serve.

Giao thức: “Please livestream”→“OK”; “Get Video”→int length+byte[] JPEG. Sai handshake trảDENY. Blacklist chặn hai IP ví dụ. read timeout10s; client rời đi thì handler đóng socket.

Client.java có main tạo cửa sổ và thread mạng; run đọc/ghép ảnh bằng readFully; paint chỉ vẽ ảnh đã có. main tạo GUI trên EDT; xử lý mạng ngoài EDT. Giữ một tham chiếu `byte[] anh = Server.anhMoi` khi gửi để length/payload cùng frame. Producer chụp một lần mỗi100ms cho mọi client.

Chạy Server/Client bằng tools/run.ps1, cần desktop chụp được màn hình. Không dùng lại tên helper trong thư mục03. Giới hạn: demo thread/client, chưa giới hạn write bị chặn; ảnh JPEG độc lập, không phải codec video.
