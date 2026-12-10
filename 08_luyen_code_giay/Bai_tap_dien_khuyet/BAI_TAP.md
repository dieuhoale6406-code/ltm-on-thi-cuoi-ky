# Điền khuyết (che đáp án)

> **Tài liệu biên soạn:** Ví dụ, lịch học, câu luyện và đáp án ở đây do tôi tổng hợp/soạn để ôn; không phải nguyên văn đề thi hay thông báo thầy. [Nguồn và phần bổ sung](../../NGUON_VA_PHAN_BO_SUNG.md).

1. TCP server: `ServerSocket server=new ___(5000); Socket s=server.___();`.
2. Gửi chuỗi: `out.___(text); out.___();` đọc bằng `in.___()`.
3. Thread: `new Handler(s).___();`.
4. UDP: `DatagramPacket p=new DatagramPacket(new byte[2048],2048); socket.___(p);`.
5. Response UDP dùng `p.___(),p.___()`.
6. UTF-8: `byte[] b=text.getBytes(UTF_8); packet length=___`.
7. TCP ảnh: `int n=dis.readInt(); byte[] b=new byte[n]; in.___(b);`.
8. Stream file: `while((n=in.read(b))!=-1) out.write(b,___,___);`.
9. Controller submit xong trả status___, body___; worker có___ để chờ việc.
10. Xem job: kiểm tra job.___ bằng user từ___, không từ form.
11. Hai người cùng đặt món cuối: khóa cả bước___và___; volatile không làm___nguyên tử.
12. UDP ảnh: ghép theo___; bỏ gói trùng bằng___; bỏ frame thiếu sau___ .
