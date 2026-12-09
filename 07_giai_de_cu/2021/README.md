# Đề 2021: ngày tháng TCP + tác vụ lâu
TCP: mỗi kết nối một thread; nhận ngày đúng dd/MM/yyyy thì cộng7 ngày, sai thì ngày hệ thống; phản hồi và đóng. Source [tcp/Server.java](tcp/Server.java), [Client](tcp/Client.java). Ngày đúng định dạng nhưng không tồn tại cũng phải coi sai.

Kiểm tra 25/11/2021 →02/12/2021; 25/12/2021 →01/01/2022; 25/02/2024 →03/03/2024; abc hoặc31/02 →ngày hệ thống. Đừng cộng riêng trường day bằng7 mà quên đổi tháng/năm.

UDP: cùng solve, thay bằng packet, trả IP/port nguồn; không accept. Câu request lâu: học mẫu queue/worker/jobId ở phần05, có đoạn trích10 dòng. Không dùng quy định thi máy/tài liệu trong đề này để suy quy định thi giấy năm nay.
