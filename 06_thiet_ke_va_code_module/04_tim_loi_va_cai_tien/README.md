# Tìm lỗi và cải tiến

> **Nguồn và phạm vi:** Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

| Dấu hiệu | Hậu quả | Sửa |
|---|---|---|
| cả hai phía read trước | chờ nhau | xác định phía gửi trước |
| read(buffer) một lần | thiếu byte | đọc đủ N/readFully |
| write(-1) đánh dấu hết file | thêm byte255 | độ dài hoặc EOF thật |
| new Thread(...).run() | vẫn tuần tự | start |
| bắt lỗi rồi while(true) tiếp | quay CPU/socket chết | break/return, close |
| solve trong request vài phút | chờ lâu, có thể timeout | jobId + worker |
| tạo thread rồi join | vẫn giữ request | phản hồi sớm |
| kiểm tra ô trống ngoài khóa | race | kiểm tra+ghi cùng khóa |
| frameLength/frameBytes cập nhật rời | lệch frame | snapshot bất biến |
| nhận UDP rồi đếm mọi packet | trùng vẫn đủ giả | seen theo index |
| get job theo id không owner | lộ kết quả | kiểm tra quyền server |
| queue vô hạn | RAM tăng/đợi dài | bounded queue + reject |

Mỗi nhận xét phải có trigger cụ thể và code sửa. Không chỉ viết “dùng đa luồng để tối ưu” mà không nói phần nào chạy đồng thời, dùng chung gì và khóa ở đâu.
