# Nhìn đề chọn mẫu
| Từ khóa trong đề | Khung |
|---|---|
| ngày hệ thống, gửi giờ | TCP01 |
| chuỗi/số/ngày, gửi một lần | TCP02 + đoạn xử lý trực tiếp |
| “lặp”, “đoán”, “đến khi đúng” | TCP03 + điều kiện dừng |
| “mỗi kết nối một luồng” | TCP04 |
| file/ảnh/mảng byte | độ dài + readFully/buffer |
| UDP | UDP02, nếu nhiều lượt thêm session/requestId |
| gói sai thứ tự/mất/trùng | frameId, packetId, seen, deadline |
| nhiều người xem, tối ưu capture | một producer + snapshot cache |
| controller, model chạy vài phút | queue/worker/jobId + polling |
| chỉ user đó xem kết quả | session owner + authorization |
| người thứ3 chỉ xem | role server kiểm tra |
| hai request cùng sửa dữ liệu | khóa/transaction cho cả kiểm tra+cập nhật |
| code một module | định nghĩa hợp đồng, chỉ code phần được hỏi |
