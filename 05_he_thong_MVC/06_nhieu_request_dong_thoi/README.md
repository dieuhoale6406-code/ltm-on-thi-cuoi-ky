# Request đồng thời

> **Nguồn và phạm vi:** Phân tích đồng thời do tôi biên soạn để giải thích dữ liệu dùng chung. Hiểu lỗi biến result chung; các giới hạn tải là lựa chọn demo. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Servlet thường có một instance dùng chung: field chứa user hiện tại/input hiện tại dễ bị request khác ghi đè. Dùng biến local cho dữ liệu mỗi request, lưu trạng thái job theo id, không dùng biến toàn cục “kết quả mới nhất” cho mọi người.

ConcurrentHashMap bảo vệ cấu trúc map nhưng không làm `size()<limit; put` nguyên tử. Submit trong JobService được synchronized để kiểm tra giới hạn + thêm đồng bộ. Worker có pool hữu hạn; không khóa toàn service suốt lúc solve.

Đặt hàng: kiểm tra stock và trừ stock cần chung transaction/khóa. Hai thao tác tách rời dễ bán quá tồn. Với một JVM có thể synchronized; nhiều server cần transaction/atomic update ở DB, Java lock trên một máy không bảo vệ các máy khác.

Đọc [OrderModule](../../06_thiet_ke_va_code_module/05_bai_mau_tong_hop/OrderModule.java): hai người mua món cuối chỉ một người thành công. Không giữ connection DB trong khi đợi worker; chỉ mở connection lúc thực sự đọc/ghi.
