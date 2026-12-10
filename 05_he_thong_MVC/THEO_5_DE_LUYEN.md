# MVC trong5 đề luyện: học một khung

> **Nguồn:** Phần điền A/B/C và giao thức bám bộ 5 đề luyện bạn cung cấp; lời giải thích, cách ôn và đối chiếu dưới đây do tôi biên soạn. Đây không phải xác nhận đề thi thật. [Bảng nguồn](../NGUON_VA_PHAN_BO_SUNG.md).

Đây là một giao thức minh họa khác demo số n trong08. Khi làm đề Word, bám UTF id/inputKey/resultKey đã cho. Không học thuộc cứng một kiểu read/write cho mọi bài TCP.

## Ba ô giống nhau trong cả5 đề

- A: start — tạo thread mới; run trực tiếp vẫn giữ thread request chờ.
- B: readUTF — Worker trả mã việc dạng chuỗi.
- C: accept — Worker là TCP Server nhận kết nối.

## Luồng phải nói và vẽ được

```mermaid
flowchart TB
    U[Browser POST] --> C[Controller]
    C --> B[BO.nop]
    B --> J[DAO tạo jobId: QUEUED]
    J --> T[BO start Xuly]
    T --> R[Controller trả202 + jobId]
    T --> W[Xuly: RUNNING / TCP gửi id + inputKey]
    W --> K[Worker xử lý lớn]
    K --> D[TCP trả id + resultKey / DAO ghi DONE hoặc FAILED]
    R --> G[Browser GET jobId / Controller / BO-DAO / View]
    D --> G
```

Hai nhánh từ start không có thứ tự thời gian cứng: thread nền có thể chạy trước/sau lúc HTTP202 được gửi. Điểm cần giữ là request không đợi xử lý lớn hoàn thành.

## Deployment

| Máy | Thành phần |
|---|---|
| Người dùng | Browser |
| Web/Tomcat | Controller, View, BO, Xuly TCP Client, DAO |
| Dữ liệu | DB trạng thái/owner/kết quả, có thể thêm kho tệp chung |
| Worker1/2 | TCP Server cổng6000 và hàm xử lý nặng |

Browser–Web dùngHTTP, Web–Worker dùngTCP, DAO–DB dùngJDBC trong sơ đồ của bộ đề. InputKey phải truy cập được từ worker; đường dẫn cục bộ của máyWeb không tự có nghĩa trên máycon.

## Năm câu tình huống, mỗi đề một ý

| Đề | Ý trả lời |
|---|---|
|01: gọi run thay start|Mã chỉ trả sau khi xử lý/đợi worker xong hoặc lỗi; request vẫn chờ.|
|02: hai worker xong trái thứ tự|jobId đi cùng request/response; kiểm tra id trước lưu, tra cứu kèm owner.|
|03: đường dẫn riêng máyWeb|Dùng kho chung hoặc gửi file qua TCP, không chỉ gửi C:/upload/a.pdf rồi coi worker có file.|
|04: worker mất kết nối|Ghi FAILED hoặc chờ retry có giới hạn; id ổn định cần đi kèm kiểm tra chống thực hiện/lưu trùng.|
|05:50 yêu cầu,2 worker|Giới hạn concurrency/pool và bounded queue; đầy thì báo bận, không nhân hiệu năng theo số thread.|

Đây là cách làm bộ đề luyện mới. Các lớp/hàm DAO, chonWorker và xuLyNang trong đoạn trích được giả định có sẵn. Bản source đầy đủ để hiểu cơ chế vẫn ở08; không cần cài hệ thống DB/Tomcat để học các mũi tên và ba ô A/B/C.
