# Tự kiểm tra — timeout và gửi lại

1. setSoTimeout có tự gửi lại không? Đáp án: không, vòng for mới làm việc đó.
2. Vì sao catch nằm trong for? Đáp án: để lần timeout chưa kết thúc toàn bộ bài.
3. Nhận được rồi mà không return thì sao? Đáp án: Client có thể tiếp tục gửi lại dù đã có kết quả.
4. Tối đa bao nhiêu lần gửi? Đáp án: 3 lần tổng cộng.
5. Vì sao không áp dụng nguyên mẫu cho trừ tiền? Đáp án: cùng yêu cầu có thể được thực hiện nhiều lần; cần chống thực hiện trùng.
