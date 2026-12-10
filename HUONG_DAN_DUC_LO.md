# Luyện đục lỗ — 40 bài, 212 ô, 5 mức

**Ôn MVC khuyết nguyên module:** mở [24 bài](05_he_thong_MVC/luyen-dien-module.html). Viết cả method có chữ ký và thân, nguyên lớp Worker hoặc JSP; các API/kiểu dữ liệu khác được cho rõ. Có đáp án toàn module, checklist tự đối chiếu, lưu nháp/JSON, bốc bài và in đề. Nháp mới lưu riêng, không xóa nháp cũ; trang40 bài bên dưới giữ nguyên tiến độ.

**Nhấp đúp [duc-lo.html](duc-lo.html) để mở trong trình duyệt.** Không cần cài thư viện, khởi động Java hoặc chạy server. Giữ file ở gốc repo để liên kết source hoạt động; khi chỉ cần điền bài, một file HTML này là đủ.

## Học từ dễ đến khó

| Mức | Bài | Nội dung |
|---|---|---|
| 1 — Nhận diện | 01–08 | dos/dis, Socket/ServerSocket, UDP packet, kiểu đọc/ghi, vai trò MVC, request lâu |
| 2 — Viết mạng | 09–16 | TCP/UDP in hoa trong main, nhiều lượt, handler.run, nhận file, timeout, chuyển giao thức, nguyên tố |
| 3 — MVC cùng máy | 17–24 | Job, Controller submit/status, thread BO, lưu kết quả, queue hữu hạn, đồng thời, session/owner |
| 4 — TCP Worker | 25–32 | BO gửi TCP trong run, Worker Server, protocol, chọn máy, luồng xử lý, deployment, lỗi/timeout |
| 5 — Tổng hợp | 33–40 | Sửa lỗi thread, thiết kế→code, code→thiết kế, upload, đặt hàng, quyền xem kết quả, chia việc, ghép toàn luồng |

Các mức đều mở sẵn. Thời gian ít thì học01–14 rồi18–21 và25–31; sau đó làm40 để nối toàn bộ kiến thức. Queue/DB/upload là biến thể thiết kế module, không phải framework cần cài trong ngày cuối.

## Cách dùng

1. Chọn mức và bài. Đọc đề cùng khung “Giả định” trước khi điền.
2. Điền đúng phần bị khuyết. Nếu dấu ngoặc/chấm phẩy đã in sẵn, không nhập lại. Giữ tên biến như mẫu.
3. Enter chấm ô đang điền; Ctrl+Enter hoặc nút “Chấm cả bài” chấm toàn bài.
4. Nhấp ô cần sửa, chọn “Gợi ý ô này”. Cần thêm thì mở đáp án của riêng ô đó hoặc cả bài.
5. Ngân hàng từ có thể dùng khi mới học; bấm một từ để chép vào ô đang chọn.
6. Sau khi hiểu, bấm “Làm lại bài này” và thử không mở trợ giúp.
7. Dùng “Xem độ phủ & chỗ hổng” và “Ôn bài còn hổng” để chọn phần cần học tiếp.

## Hiểu đúng kết quả chấm

- **Đúng tự điền:** mọi ô đúng, không mở trợ giúp trong lượt gần nhất. Đây là kết quả tự luyện, không chứng minh bạn sẽ viết được toàn chương trình trong phòng thi.
- **Đúng có trợ giúp:** mọi ô đúng nhưng đã xem gợi ý, đáp án hoặc ngân hàng từ; bài vẫn thuộc phần nên tự làm lại.
- **Còn sai:** đã chấm nhưng còn ít nhất một ô sai/trống.
- Sửa nội dung sau khi chấm sẽ bỏ kết quả cũ của bài; chấm lại để cập nhật.
- Code phân biệt chữ hoa/thường; bỏ qua khoảng trắng giữa token, giữ nội dung trong chuỗi. Câu lý thuyết chấp nhận các đáp án tương đương đã khai báo và không phân biệt hoa/thường/dấu tiếng Việt.
- Trang không biên dịch code hoặc hiểu mọi cách viết Java tương đương. Nếu bạn dùng một cách đúng khác mẫu nhưng bị báo sai, xem đáp án mẫu và đối chiếu hợp đồng của ô. Các bài thiết kế chấm thuật ngữ/điểm trọng tâm, không thay cho người chấm bài tự luận.

## Lưu tiến độ

Phần điền, kết quả, trợ giúp đã xem và bài gần nhất được lưu bằng localStorage của trình duyệt. Dùng lại cùng trình duyệt/file để tiếp tục. Chế độ riêng tư, xóa dữ liệu trình duyệt hoặc chuyển đường dẫn có thể làm mất tiến độ; có nút xuất JSON để giữ bản sao, chưa có chức năng nhập lại JSON. Không có dữ liệu nào được gửi qua mạng.

Code mẫu TCP/UDP xử lý ngay trong main/run, không yêu cầu học helper solve/Chuoi. MVC giữ Controller/BO/Model vì đề yêu cầu mô hình; đoạn TCP client hiện ngay trong thread BO. Hàm Model.solve là nghiệp vụ lớn thực sự. Các đoạn trích không phải lúc nào cũng là chương trình Java độc lập; mỗi bài ghi rõ giả định.


Bản thống nhất cách viết dùng dis/dos và gộp giá trị chỉ chuyển tiếp. Bài09,10,18,27,34 đổi nghĩa một số ô, nên lần đầu mở bản mới chỉ lượt làm cũ của5 bài này được xóa; các bài khác giữ tiến độ. Lần mở sau giữ bình thường.


Bài13 hiện dùng writeInt độ dài/readFully, khớp bản chính truyền file TCP. Chỉ phần điền/kết quả/trợ giúp cũ của bài13 được xóa một lần khi mở bản mới; các bài khác giữ nguyên. Bản long độ dài và buffer vẫn ở source bổ sung.


Bản BO Thread/queue theo tài liệu mới: bài17/18/19/25/28/34/40 đã đồng bộ Job(long input), submit enqueue, start BO một lần và run lấy queue. Chỉ bài19/25/34/40 đổi đáp án nên phần điền/kết quả/trợ giúp cũ của4bài này được xóa một lần; các bài khác giữ tiến độ.
