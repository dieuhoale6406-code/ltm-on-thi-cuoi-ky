# Đề 2022: ngày tuyệt vời TCP và UDP
Source [TCP](tcp/Server.java), [UDP](udp/Server.java), mỗi thư mục có Client. Parse ngày có thật; kiểm tra cả day, month, year là số nguyên tố. 23/11/2027 → “Day la 1 ngay tuyet voi”; 01/01/2024 →“Ngay binh thuong”; 31/02/2024 →“Khong dung dinh dang”. Hai nhánh sau là quy ước phản hồi vì đề chỉ chỉ định chuỗi cho nhánh đúng.

Giữ khung nhiều client cho TCP. UDP demo nhận/xử lý ngắn tuần tự nhưng vẫn trả đúng peer; nếu phải xử lý lâu, copy payload/peer sang worker, không để thread khác dùng buffer đang bị tái sử dụng.

Luyện: tự thay solve trong cả hai giao thức; che code lớp SoNguyenTo và viết vòng i<=n/i để tránh tràn i*i khi miền lớn.
