# Java tối thiểu — P1
Imports hay dùng: `java.net.*`, `java.io.*`, `java.util.*`. Lớp public phải cùng tên file. Điểm vào: `public static void main(String[] args) throws Exception`.

`try (Socket s = ...) { ... }` tự đóng socket cả khi có exception. Trong handler nhiều client, không đặt socket mới nhận vào try của luồng `accept` rồi thoát block trước khi handler dùng xong.

`String.equals()` so nội dung; `==` so tham chiếu. Đổi chuỗi số bằng `Integer.parseInt`, cần xử lý đầu vào sai. `split(",")` tách tọa độ; `split("\\|", 2)` tách requestId và payload, tối đa hai phần.

`Thread t = new Thread() { public void run() { /* xử lý ở đây */ } }; t.start();` tạo thực thi song song. `new Thread(...).run()` chạy trên luồng hiện tại. Lambda bắt biến local phải final hoặc không gán lại. `static` là dùng chung giữa các đối tượng trong một JVM; không tự an toàn luồng.

Không dùng `catch(Exception e){}` để che lỗi. Với ví dụ viết tay, `catch(IOException e){...}` kết thúc phiên và đóng socket; vòng accept ngoài vẫn tiếp tục.
