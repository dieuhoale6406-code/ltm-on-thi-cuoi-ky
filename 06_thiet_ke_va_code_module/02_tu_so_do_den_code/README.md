# Từ sơ đồ đến code module

> **Nguồn và phạm vi:** Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

Đề chỉ yêu cầu một module: viết interface với phần còn lại, class, dữ liệu và phương thức chính, xử lý lỗi/đồng thời. Đừng viết toàn GUI làm hết thời gian. Ví dụ Controller biết service.submit(owner,input), service.find(id,owner); worker biết solve(input), repository.update(...).

Code module upload: lấy stream, giới hạn dung lượng, sinh tên server, ghi file, enqueue đường dẫn. Không tin tên file client làm đường dẫn. Nếu enqueue thất bại, quyết định xóa file tạm hoặc lưu trạng thái chờ, tránh file rác không có job.

Source [UploadModule.java](../05_bai_mau_tong_hop/UploadModule.java) triển khai phần lưu file bằng JDK. Servlet tương ứng dùng @MultipartConfig, request.getPart(...).getInputStream(), sau đó gọi module; nếu upload là yêu cầu của đề mới cần học API này.

Mẫu trả lời: giả định auth đã có; input là InputStream; output Path hoặc IOException; tối đa1MB; tên UUID; dọn file khi thất bại. Viết rõ hợp đồng trước code để người chấm theo được.
