# Từ đề bài đến sơ đồ
Quy trình 5 bước: gạch tác nhân; liệt kê chức năng; chọn trạng thái/dữ liệu; đặt thông điệp/endpoint; chia module và vẽ thứ tự gọi. Chọn TCP/UDP phải gắn yêu cầu đúng dữ liệu hay độ trễ.

Ví dụ convert file: User → UploadController → FileStore → JobService.submit → Queue → ConvertWorker → JobRepository/ResultStore. User → StatusController → JobRepository → View. Dữ liệu Job: id, ownerId, inputPath, state, resultPath, error, createdAt. Không nhét mảng file lớn vào session.

Với livestream: CaptureProducer → FrameCache; Client → Handshake/AccessCheck → FrameSender → ảnh. Với caro: Client → ConnectionHandler → Room → GameState; Room broadcast tới player và spectator. Mỗi phòng trạng thái riêng.

Tự luyện: thiết kế hệ thống kiểm tra đạo văn; khoanh module bạn phải code và định nghĩa input/output của nó trước.
