# MVC — thuộc 5 lõi code ngắn trước

**Mở [trang luyện](luyen-dien-module.html), chọn “Cốt lõi — điền2–4 dòng”.** Khung hỗ trợ đã cho sẵn; có thể mở ra đọc khi cần. Nháp bản cũ giữ ở mức “Cả module”, nháp hai mức lưu riêng.

## 5 phần cần nhớ

**1. Worker nhận và xử lý — Worker: đã có dis/dos trong run**

```java
dos.writeLong(Model.solve(dis.readLong()));
dos.flush();
```

**2. BO mở Thread gửi Worker — BO: đã có job, n, dis/dos trong Thread nền**

```java
dos.writeLong(n);
dos.flush();
job.result = Long.toString(dis.readLong());
job.state = "DONE";
```

**3. POST trả View sớm — POST: phần chuyển sang View được cho sau khối này**

```java
Job job = bo.submit(n);
resp.setStatus(202);
```

**4. GET chỉ hỏi kết quả — GET: id đã kiểm tra, job đã khai báo**

```java
job = bo.find(id);
if (job == null) { resp.sendError(404); return; }
```

**5. View tự tải lại — View: state/id và HTML hiển thị đã cho**

```jsp
<% if (!state.equals("DONE") && !state.equals("FAILED")) { %>
    <meta http-equiv="refresh"
          content="1;url=<%= request.getContextPath() %>/jobs?id=<%= request.getAttribute("id") %>">
<% } %>
```

## Rút thế này có thiếu không?

Đây là **phần điền vào khung đề đã cho**, không phải toàn bộ hàm độc lập. Không có helper bí mật: mở “Khung đã cho” hoặc “Ghép vào khung” để thấy Thread, try, socket, stream, bắt lỗi và forward.

Nếu đề yêu cầu viết cả hàm, chọn **Cả module** để luyện bản4–17 dòng. Không xóa Thread nền, xử lý lỗi/đóng socket hoặc trả View khi đề chưa cho sẵn.

Job/Model và protocol long→long được cho ngay trên trang. Các bài do tôi soạn theo3 ý thầy: Worker tiếp tục nhận việc; POST trả sớm; View hỏi trạng thái định kỳ. Không phải đề chính thức; DAO/account/queue theo yêu cầu từng đề. [Nguồn](../NGUON_VA_PHAN_BO_SUNG.md).

## Chỉ tra khi cần

- [CODE_GIAY đầy đủ](08_mvc_tcp_worker/CODE_GIAY.md).
- [Source và hướng dẫn IDE](08_mvc_tcp_worker/README.md).
- [MVC trong5 đề Word](THEO_5_DE_LUYEN.md), dùng đúng UTF id/inputKey/resultKey.
- [Đổi theo module đề hỏi](../06_thiet_ke_va_code_module/VI_DU_HAI_KIEU_DE.md).

Trang luyện mở offline, không cần Java/Tomcat/server. Đáp án và checklist để tự đối chiếu, không tự chấm đúng/sai toàn module.
