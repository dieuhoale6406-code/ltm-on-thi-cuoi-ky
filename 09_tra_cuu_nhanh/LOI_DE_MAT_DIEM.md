# Lỗi dễ mất điểm
1. Sai port/host giữa hai phía; localhost nhầm máy.
2. Hai đầu cùng read; thiếu flush khi dùng buffer; writeUTF đọc bằng readLine.
3. read một lần tưởng đủ file; ghi cả buffer thay vì n byte; gửi -1 giả EOF.
4. Nhầm String.length với byte[].length khi gửi UDP.
5. Decode cả buffer, không getLength; tái dùng DatagramPacket quên reset length.
6. Reply về cổng server thay vì port nguồn client.
7. run thay start; đóng socket từ acceptor quá sớm.
8. Catch rỗng, vòng đọc tiếp sau EOF; danh sách client giữ socket chết.
9. Trả lời QUIT không thống nhất; client đợi response không có.
10. Hiểu setSoTimeout là timeout cho toàn solve hoặc write.
11. Khóa collection nhưng tách check và update; volatile++ không nguyên tử.
12. Chụp màn hình riêng từng client; đọc length và byte từ hai frame.
13. Gọi network trong paint/EDT; UI đứng.
14. Ghép UDP theo thứ tự nhận; đếm gói trùng như gói mới; không bỏ frame cũ.
15. Controller join worker hoặc giữ response sau return; field servlet chứa currentUser.
16. Không kiểm tra owner khi xem job; queue/kho kết quả không giới hạn.
17. Regex ngày hợp dạng nhưng31/02 vẫn được nhận; n=1 bị coi nguyên tố.
18. Đảo chiều dấu >/< trong đoán chuỗi; dùng Math.pow(double) cho modulo.
