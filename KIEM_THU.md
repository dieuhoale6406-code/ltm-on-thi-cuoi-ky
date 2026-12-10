# Trạng thái xác minh source hiện tại

Lần rà toàn repo này chỉ đọc/sửa source và tài liệu theo yêu cầu của bạn. **Không biên dịch Java, không chạy chương trình Java, không mở web/GUI, không chạy server hoặc kiểm thử mạng.**

Đã rà tham chiếu Markdown, đối chiếu các bản CODE_TAY được sửa với source và kiểm tra dữ liệu HTML đục lỗ còn 40 bài/212 ô. Các bài MVC đã đổi về cùng protocol long → long; không coi đây là xác nhận chương trình đã chạy đúng.

Code giấy Servlet là đoạn trích module với các giả định được ghi ngay phía trên; các source JDK HTTP, Servlet/JSP, GUI và toán nâng cao là tài liệu bổ trợ. Nhãn nguồn nằm ở từng bài và [bảng nguồn toàn repo](NGUON_VA_PHAN_BO_SUNG.md).

Một số phiên bản trước từng được biên dịch hoặc rà riêng; kết quả lịch sử đó không xác nhận cho source đã sửa lần này. Các dòng đầu ra trong hướng dẫn chạy là kết quả mong đợi, không phải kết quả chạy mới.

`tools/run.ps1` và `tools/check.py` chỉ là công cụ tùy chọn nếu bạn muốn tự chạy về sau. Không cần dùng chúng để học source hay mở HTML offline.

Lần bám hai đề2025: thêm biến thể UDP đoán chuỗi/livestream, sửa Client TCP nhập tay kèm gợi ý, thêm blacklist tĩnh/log livestream. Chỉ sửa/rà source, không biên dịch hoặc chạy Java/server/GUI.

Đối chiếu ảnh bảng và3 ý thầy về MVC: bổ sung Controller Servlet trả View/JSP tự GET trong CODE_GIAY, phân biệt vòng đời WorkerServer/Thread công việc và HTTP/TCP timeout. Bản JDK HTTP đã có View tự tải lại từ trước. Chỉ rà tài liệu; không biên dịch/deploy Servlet/JSP hoặc chạy web/Worker.

Rút hai bài2025 theo mẫu người học: Server Thread trong main, Client livestream JPanel; Client đoán chuỗi cơ bản và ClientGoiY riêng. Không biên dịch/chạy Java/GUI; chỉ rà source và tài liệu.

Rà khả năng đổi module MVC theo đề: ghi rõ phạm vi ví dụ n², thêm bảng đối chiếu hợp đồng/caller/protocol và checklist. Sửa ví dụ06/ghi chú bộ5 đề còn nhắc cờ boolean cũ về long→long. Chỉ rà văn bản, không biên dịch/chạy chương trình.

Sửa theo lỗi IDE “Job cannot be resolved to a type”: thêm project/source-root riêng cho tám file MVC08 và workspace VS Code tắt auto-build. Chặn id null/rỗng trước khi tra Map, bắt input n sai trong đoạn Servlet và chặn mở JSP thiếu state. Đồng bộ code giấy với source hiện tại. Không biên dịch/chạy Java, không nạp lại IDE để xác nhận marker đã hết.

Trang MVC5 module mới: chỉ tạo/rà dữ liệu bài luyện, khung/đáp án và mã HTML/JS; không chạy Java/server/Tomcat hoặc mở trình duyệt kiểm thử giao diện. Điểm hoàn thành trên trang là tự đánh giá của người học.

Rút MVC còn2–4 dòng cốt lõi, giữ mức cả module và nháp cũ riêng. Chỉ sửa bài luyện/tài liệu, không thay source Java; không chạy Java/server hoặc mở trình duyệt kiểm thử giao diện.


## Lần sửa khuyết nguyên module (hiện tại)

Thay bản lõi2–4 dòng bằng24 module đầy đủ; rút BO/Worker và dùng POST→redirect→GET, đồng bộ CODE_GIAY. Chỉ rà tĩnh:24 id/hợp đồng/đáp án, chữ ký và giao thức hai đầu, JSON/DOM/link HTML, cú pháp JavaScript bằng node --check, git diff. Không biên dịch/chạy Java, không server/Tomcat, không mở browser/GUI để test. Không khẳng định đã kiểm thử runtime.

File .java.txt trong dap-an-module là method đầy đủ trong lớp/imports được đề cho; không phải chương trình độc lập. Hai file .java Worker cần Model/FileModel đúng bài. Trạng thái hoàn thành/checklist HTML do người học tự đánh dấu. Các ghi chú5 bài/lõi2–4 dòng ở trên là lịch sử.


## Rút gọn UDP hai bài2025

Chỉ đọc/sửa source, đối chiếu CODE_TAY với Java, kiểm tra delimiter/tên lớp/cặp port/giao thức và liên kết. Không chạy hoặc biên dịch Java, không GUI/server/mạng. Bản livestream một gói có điều kiện ảnh160×90 và≤60000byte được ghi rõ, đặt lại DatagramPacket.length sau OK; bản chia/ghép giữ riêng cổng5556. Không coi rà tĩnh là xác nhận chạy đúng.


## Truyền file TCP: write/readFully

Đổi bản chính thành writeInt(length)→write(data) và readInt→readFully→Files.write; đồng bộ CODE_TAY/README/LUYEN_TAP, chú thích bản long-buffer và bài13 HTML (vẫn40bài/212ô). Chỉ rà source, so khớp code và cú pháp JavaScript; không chạy hoặc biên dịch Java, không mở server/browser.


## MVC queue đơn giản theo tài liệu mới

Sửa source thật thành BO extends Thread dùng queue, start một lần; bỏ cap100/round-robin/worker metadata. Đồng bộ8file source liên quan, CODE_GIAY, bộ24 bài/đáp án và các bài đục lỗ có hợp đồng thay đổi. Chỉ rà tĩnh source, dữ liệu/links/JavaScript; không biên dịch/chạy Java, không server/GUI/browser. Không coi đây là xác nhận runtime.
