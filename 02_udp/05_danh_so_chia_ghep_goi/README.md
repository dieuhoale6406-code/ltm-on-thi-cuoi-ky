# 05 — Chia một ảnh thành nhiều gói, rồi ghép lại

> **Nguồn và phạm vi:** Ý tưởng chia ảnh có trong buổi 11; demo một frame và header 20 byte do tôi chọn. Khi ôn ảnh UDP; khác header 16 byte trong đề luyện 02. [Bảng nguồn toàn repo](../../NGUON_VA_PHAN_BO_SUNG.md).

**Nguồn:** ý tưởng chia ảnh có trong code buổi 11 bạn cung cấp. Hai file ở đây là bản tôi biên soạn để tách phần UDP khỏi Robot/Swing. Header 20 byte là lựa chọn của bản này, **không phải định dạng chép từ code thầy**.

## Có cần học ngay không?

Học 01–02 trước. Đọc bài này khi ôn chia sẻ màn hình UDP hoặc đề yêu cầu chia/ghép dữ liệu. Nếu chỉ ôn gửi chuỗi cơ bản, có thể để sau. Bản hiện tại chỉ xin và ghép **một frame**, không quản lý nhiều frame đang đến đồng thời.

## Ví dụ dễ hình dung

Thay ảnh bằng `byte[3500]` (các byte bằng 0) để không cần code chụp ảnh. Mỗi gói mang tối đa 1000 byte dữ liệu:

| Chỉ số gói | Vị trí bắt đầu | Số byte |
|---|---|---|
| 0 | 0 | 1000 |
| 1 | 1000 | 1000 |
| 2 | 2000 | 1000 |
| 3 | 3000 | 500 |

- Số gói: `(frame.length + 999) / 1000`, tức chia cho 1000 rồi làm tròn lên.
- Vị trí: `index * 1000`.
- Số byte gói cuối: `Math.min(1000, length - index * 1000)`.

## Mỗi gói mang gì?

```text
frameId (long, 8 byte)
length  (int,  4 byte) — tổng số byte của ảnh
index   (int,  4 byte) — chỉ số mảnh, từ 0
count   (int,  4 byte) — tổng số mảnh
dữ liệu (tối đa 1000 byte)
```

Tổng phần đầu = 20 byte. `ByteBuffer` giúp đặt số và byte vào chung một mảng: Server `putLong/putInt`, Client `getLong/getInt` **cùng thứ tự**. `b.array()` lấy mảng để gửi; `ByteBuffer.wrap(...)` đọc lại mảng nhận được.

## Client chỉ làm 4 việc

1. Gửi một byte bất kỳ để xin frame; Server không xét nội dung yêu cầu này.
2. Gói hợp lệ đầu tiên quyết định `frameId`, cấp mảng `frame` và `seen`.
3. Đọc chỉ số, chép dữ liệu vào `index * 1000`; nếu `seen[index]` đã true thì bỏ gói trùng. Bỏ cả gói khác frameId.
4. Đủ `count` mảnh thì hoàn thành; một lần chờ nhận quá 2 giây thì báo thiếu và bỏ frame. Đây là timeout mỗi lần nhận, không phải giới hạn 2 giây cho toàn bộ lượt ghép.

Server gửi bình thường, đã bỏ phần cố tình gửi ngược/gửi trùng. Client vẫn ghép theo chỉ số nên không phụ thuộc thứ tự đến. Các kiểm tra length/index giúp tránh chép ra ngoài mảng; không cần học thuộc như một bài nghiệp vụ riêng.

`socket.connect(...)` ở Client UDP chỉ cố định máy/cổng giao tiếp, không tạo bắt tay TCP. Vì đã có đích nên gói xin frame không cần ghi lại địa chỉ. Các bài 01–04 dùng cách ghi đích ngay trên DatagramPacket để học trước.

## Đừng trộn định dạng giữa các bài

Đề luyện 02 trong bộ 5 đề dùng **16 byte** vì tự tính count từ length. Bản này dùng **20 byte** vì gửi cả count, thống nhất với [bản chia sẻ màn hình UDP](../../04_ung_dung_trong_buoi_hoc/04_chia_se_man_hinh_UDP/README.md). Đi thi theo đúng header đề cho; hai định dạng không gửi nhận lẫn nhau được. Code buổi 11 lại dùng metadata riêng và chỉ số mảnh cuối gói.

## Source và cách chạy nếu muốn

[Server.java](Server.java) · [Client.java](Client.java) · [Code viết tay](CODE_TAY.md).

```powershell
./tools/run.ps1 -Example 02_udp/05_danh_so_chia_ghep_goi -Main Server
./tools/run.ps1 -Example 02_udp/05_danh_so_chia_ghep_goi -Main Client
```

Nhánh hoàn thành in `Ghep du 3500 byte`; nếu mất gói có thể báo thiếu. Đây là demo một frame từ Server của bài; không phải bộ ghép livestream hoàn chỉnh.
