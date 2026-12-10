# Trạng thái kiểm tra

Lần thống nhất dis/dos và gộp biến chuyển tiếp: chỉ rà source/tài liệu và dữ liệu bài luyện, không biên dịch Java hoặc chạy server.

Bản đơn giản hóa main/run được sửa theo yêu cầu mới: chỉ rà source/tài liệu; không biên dịch, không mở server, không chạy kiểm thử. Kết quả kiểm tra lịch sử bên dưới không phải xác nhận cho bản vừa sửa.

Phần `05_he_thong_MVC/08_mvc_tcp_worker` được bổ sung sau đó theo yêu cầu học source: **không biên dịch, không chạy server, không chạy kiểm thử**. Các lệnh và đầu ra trong README là hướng dẫn/kết quả mong đợi.

Theo yêu cầu người học, đã dừng chạy thử/biên dịch và ưu tiên bàn giao source để học. Không cần chạy kiểm thử để sử dụng cẩm nang hoặc HTML.

Trước khi dừng, 27 nhóm source Java độc lập đã biên dịch được bằng chế độ Java17. Kiểm tra helper đã qua: ngày STRICT, số học đối chiếu vét cạn miền nhỏ, ghép frame đảo/trùng/thiếu, job owner/completion/giới hạn queue. Một số source bổ sung sau đó chưa được biên dịch lại.

Chưa hoàn thành kiểm thử end-to-end mạng: môi trường chặn kết nối loopback với WinError10013. Chưa deploy Servlet/JSP, chưa kiểm tra chụp màn hình/GUI trực tiếp, chưa chạy kiểm tra tương tác HTML. Không coi đây là các phần đã chạy xác nhận.

`tools/check.py` là script tùy chọn để tự kiểm tra sau nếu muốn, không cần dùng trong ngày ôn cuối. `tools/run.ps1` chỉ biên dịch/chạy bài được chọn; hướng dẫn ở README.md.


Lần dọn cấu trúc: đã bỏ helper không còn được ví dụ sử dụng và các ca kiểm thử helper cũ; bài TCP04 giữ phiên đến QUIT. Chỉ rà tham chiếu/tài liệu, không biên dịch hoặc chạy server.


Bài TCP05 đổi sang EOF; bản độ dài giữ riêng. Chưa biên dịch/chạy Java hoặc truyền file thực tế theo yêu cầu học source.


Lần làm rõ socket/caro/màn hình/5 đề: đã rà source và nội dungWord/đáp án, bổ sung ClientGUI và ghi chú giao thức; chưa biên dịch/chạy Java hoặc GUI/server theo yêu cầu học source.
