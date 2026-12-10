# Tự kiểm tra — chia/ghép frame

1. 3500 byte, mỗi mảnh tối đa 1000 byte: cần mấy mảnh? Đáp án: 4.
2. Mảnh index=2 chép vào đâu? Đáp án: offset 2000.
3. Mảnh cuối dài bao nhiêu? Đáp án: 500 byte.
4. Vì sao không received++ khi nhận lại mảnh cũ? Đáp án: đếm trùng sẽ tưởng đã đủ ảnh.
5. Header này vì sao 20 byte? Đáp án: long 8 + ba int 4. Đề dùng header 16 byte thì phải theo đúng đề.
