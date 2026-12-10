# Đọc code suy ra thiết kế

> **Nguồn và phạm vi:** Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Tìm main/endpoint → lần theo lời gọi → liệt kê trạng thái dùng chung → đánh dấu điểm block. Với `server.accept(); new Handler(s).start()`, sơ đồ có acceptor + nhiều handler. Với `Map<roomId,Room>`, có quản lý phòng; với queue.take trong worker, có producer/consumer.

Tìm `static`, field servlet, collection, synchronized, volatile: chúng nói ai chia sẻ dữ liệu và ai bảo vệ dữ liệu. Tìm readUTF/writeUTF/readInt để vẽ protocol theo thứ tự, không chỉ tên lớp. Tìm close/finally để biết vòng đời.

Ví dụ đọc JobService: submit tạo Job, thêm map, execute Runnable; do đó Controller không trực tiếp solve, executor có queue, worker chuyển state, map là kho RAM. Không được suy thành message broker/DB nếu code không có.

Bài tập: vẽ lại luồng của Server livestream TCP trong 6 hộp và ghi mỗi hộp chạy luồng nào. Đáp án: main acceptor, access check, handler, producer chụp riêng, cache chung, client network + EDT.
