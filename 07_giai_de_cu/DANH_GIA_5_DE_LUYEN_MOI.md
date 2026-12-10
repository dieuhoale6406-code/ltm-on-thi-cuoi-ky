# Đánh giá bộ “5 đề luyện cuối kỳ LTM điền code Java”

Đã đọc5 đề Word và “Đáp án và hướng dẫn chấm5 đề”, kể cả hai sơ đồ trong đáp án. **Bộ này phù hợp luyện theo lời dặn hiện tại**: mỗi đề có1 bài mạng6đ và1 câu MVC/BO/TCP Worker4đ, có vẽ luồng và deployment. Bìa ghi rõ “ĐỀ THI THỬ”, “Tự luận viết tay”,60 phút. Đây là tài liệu luyện, chưa có bằng chứng là đề thi chính thức của thầy hoặc đề cũ đã thi.

Khác với11 tệp đề cũ trước đó yêu cầu nộp tệp/kết quả thực thi: bộ mới này được biên soạn theo hình thức điền code giấy. Phần đáp án tự ghi căn cứ từ buổi học và đề cũ; điều đó không biến nó thành đề chính thức.

## Nên làm theo thứ tự nào?

| Thứ tự học | Đề | Đánh giá |
|---:|---|---|
|1|03 — TCP truyền tệp|Cơ bản nhất: accept/start, đọc buffer đến EOF, write đúng n byte. Cùng ý tưởng bản file ngắn trong repo, chỉ đổi từ từng byte sang buffer.|
|2|04 — TCP đoán chuỗi|Luyện phiên nhiều lượt, regex, compareTo, continue/break. Không bắt làm client tự tìm nhị phân nên vừa sức hơn bản đề cũ có gợi ý tự động.|
|3|05 — TCP cờ caro|Đúng nội dung lớp: role, lượt, ô trống, nhiều client, stream sự kiện; cần hiểu vùng khóa.|
|4|01 — TCP chia sẻ màn hình|Học handshake, timeout, writeInt/readInt/readFully, snapshot ảnh chung. Hàm hiển thị/capture được coi đã có trong phần mạng.|
|5|02 — UDP ghép mảnh ảnh|Khó nhất: count, offset, header, IP/port nguồn, seen/BitSet và ghép nhiều frame. Học sau khi chắc UDP request/response.|

**Phần MVC học chung một lần**, không phải5 chương trình khác nhau: A=start, B=readUTF, C=accept. Điều phải giải thích là vì sao trả sớm, dữ liệu theo jobId, inputKey ở kho dùng chung, worker lỗi và giới hạn tải.

## Đáp án có ổn không?

Các ô1–8 của5 bài mạng và A/B/C của câu MVC khớp code đã cho. Hai sơ đồ đáp án đặt đúng BO/Xuly TCP Client trên máyWeb, Worker TCP Server trên máycon, DAO trênWeb truy cập CSDL ở máy dữ liệu. Luồng tách nhánh xử lý nền và phản hồi HTTP202 là đúng hướng.

Đây là các đoạn trích có giả định, không phải toàn bộ phần mềm chỉ cần dán vào main là chạy. Các hàm như hienThi, veQuan, datCo, ghiHeader, chonWorker, xuLyNang và lớp DAO/Worker được cho sẵn hoặc giả định. Khi thi điền code, bám hợp đồng của chúng; không cần tự viết lại mọi hàm phụ để điền8 ô.

## Những điểm cần ghi chú khi học

### 1. try(soc), var và flush
- try(soc) cần Java9+ và soc là local/parameter không gán lại hoặc field final. Nếu soc là field của Xuly, khai báo final Socket soc trong bản đầy đủ.
- var cần Java10+. Có thể học với DataInputStream dis/DataOutputStream dos rõ kiểu; repo dùng JDK17.
- Các đề tạo DataOutputStream trực tiếp trên socket, không bọc BufferedOutputStream, nên thiếu flush không mặc nhiên là lỗi. Nếu thêm buffer thì flush sau mỗi nhóm thông điệp trước khi chờ; mẫu repo vẫn giữ flush để dễ nhớ ranh giới gửi.

### 2. Đề01: ảnh dài bao nhiêu phải đọc đủ bấy nhiêu
byte[] img=frame giữ một snapshot cho length+payload. Không thay bằng hai lần truy cập frame vì producer có thể thay ảnh giữa chừng. Bản đầy đủ nên kiểm tra length trước cấp buffer và xử lý lỗi ảnh; đề đã giả định frame hoàn chỉnh. setSoTimeout là chờ đọc, không phải deadline cho toàn bộ livestream.

### 3. Đề02: header16 byte không phải header20 của repo
Đề dùng frameId(long8)+len(int4)+pid(int4)=16 byte; count được tính từ len và size. Repo dùng thêm count(int4), tổng20 byte. Hai giao thức đều hợp lệ nếu server/client khớp, không dùng chéo offset16/20.

Đề đã giả định header được giải mã/kiểm tra. Code chạy đầy đủ còn phải kiểm tra n/offset, timeout frame thiếu, giới hạn bộ nhớ và xử lý gói cũ/trùng đến sau khi frame đã xóa. Dùng seen.cardinality để không đếm gói trùng thành đủ giả.

### 4. Đề03: vẫn là EOF
Đọc buf4096 đến-1, ghi out.write(buf,0,n), server đóng sau file. Không cần write(-1), cũng không có header độ dài trong đề này. Chỉ đối chiếu số byte chưa phải kiểm tra nội dung/hash đầy đủ.

### 5. Đề04: chiều so sánh và vòng lặp
Nếu k=y.compareTo(x)>0 thì y lớn hơn x, phản hồi ">". Secret x tạo một lần cho mỗi phiên. Sai định dạng dùng continue; đoán đúng dùng break. Đừng tạo secret lại mỗi lượt.

### 6. Đề05: người xem và thứ tự sự kiện
`if ("VIEW".equals(vai)) return;` chỉ giữ được người xem nếu phần quản lý kết nối vẫn giữ socket mở sau khi handler đó return. Nếu bọc toàn bộ bằng try(soc)/finally close rồi return, người xem sẽ bị ngắt. Bản repo giữ handler người xem chờ đọc/đóng phiên, vẫn nhận broadcast qua output riêng.

synchronized(d) bảo vệ một thông điệp MOVE gồm UTF/int/int/UTF khỏi bị trộn byte. Nó không tự bảo đảm thứ tự phát sự kiện của hai nước đi từ hai thread. Muốn hệ thống đầy đủ: kiểm tra+cập nhật+đưa sự kiện vào hàng phát theo thứ tự của phòng, hoặc xử lý tuần tự mỗi phòng. CaroRoom.move của repo khóa cùng phòng và broadcast trong đó để đơn giản hóa; hạn chế là client chậm có thể chặn phòng.

### 7. MVC: giao thức riêng của bộ đề
Web gửi UTF jobId + UTF inputKey; Worker trả UTF jobId + UTF resultKey. Kiểm tra returnedId để gắn đúng việc, owner để cho đúng người xem. Không ghép với bản demo số học trong repo hiện dùng long→long; cờ boolean của bản cũ đã bỏ.

Tệp đã có trên máyWeb không tự xuất hiện ở máyWorker. Dùng kho chung hoặc gửi độ dài+byte. Timeout không tự hủy tác vụ.50 thread không làm2 máyWorker nhanh gấp50; cần pool/hàng đợi hữu hạn theo khả năng thực tế.

## Nguồn
Thư mục người học cung cấp: “5 đề luyện cuối kỳ LTM điền code Java”, gồm Đề01 TCP chia sẻ màn hình, Đề02 UDP ghép mảnh ảnh, Đề03 TCP truyền tệp, Đề04 TCP đoán chuỗi, Đề05 TCP cờ caro và đáp án chung. Chỉ ghi nhận nội dung/nhận xét, không đưa các fileWord gốc lên repo.
