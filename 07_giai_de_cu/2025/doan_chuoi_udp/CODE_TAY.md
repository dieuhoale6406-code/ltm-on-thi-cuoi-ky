# Đoán chuỗi UDP — code tay

**Nguồn:** tôi chuyển từ bài TCP05/2025, không phải đáp án thầy. Đề gốc hỏi mô tả chuyển UDP; source để bạn luyện thêm. [Yêu cầu và giới hạn](README.md).

Nhớ **một socket/Client suốt ván → Map IP+cổng giữ x → receive y → so sánh → send về nguồn**. UDP không có accept hay Thread giữ kết nối riêng.

## Server.java — nguyên file

x sinh một lần cho mỗi IP+cổng, không sinh lại theo từng gói. Chỉ dùng ký tự A–Z/a–z; y không bắt buộc dài30 vì đề chỉ kiểm tra định dạng chữ. Dấu so sánh là y so với x.
~~~java
// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.net.*;
import java.util.*;

public class Server {
    public static void main(String[] args) throws Exception {
        Map<SocketAddress, String> secrets = new HashMap<>();
        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random r = new Random();
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                SocketAddress peer = p.getSocketAddress();
                String x = secrets.get(peer);
                if (x == null) {
                    x = "";
                    for (int i = 0; i < 30; i++) x += a.charAt(r.nextInt(52));
                    secrets.put(peer, x);
                }
                String y = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String reply = !y.matches("[A-Za-z]+") ? "Khong dung dinh dang"
                    : y.compareTo(x) > 0 ? ">" : y.compareTo(x) < 0 ? "<"
                    : "Chuc mung vi da doan dung";
                byte[] data = reply.getBytes("UTF-8");
                socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                if (reply.equals("Chuc mung vi da doan dung")) secrets.remove(peer);
            }
        }
    }
}
~~~

## Client.java — bản mạng cơ bản

Nhập → gửi → nhận → in; thắng thì dừng. Giữ socket để giữ đúng IP+cổng. Bản này chưa có gợi ý của phần điểm tối đa.

~~~java
// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
// BAN CO BAN: phan goi y de dat du yeu cau nam trong ClientGoiY.java.
import java.net.*;
import java.util.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(1000);
            while (sc.hasNextLine()) {
                byte[] data = sc.nextLine().getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
~~~

socket.connect ở UDP chỉ đặt địa chỉ đích và lọc gói nhận từ peer đó, **không bắt tay hay bảo đảm truyền tin như TCP**. Vì đã đặt đích, DatagramPacket gửi chỉ cần data và data.length. Nếu đề cho kiểu ghi đủ IP/port thì dùng new DatagramPacket(data, data.length, InetAddress.getByName("localhost"),5555), không cần connect.

## ClientGoiY.java — muốn đủ phần gợi ý của đề

Thay Client bằng file này, không ghép cả hai thành một lớp. Chỉ thêm prefix và lo/hi để gợi ý ký tự tiếp theo; nhấn Enter dùng gợi ý hoặc nhập y khác.

~~~java
// NGUON: Ban on tap tu bien soan tu de TCP2025; de chi hoi mo ta chuyen UDP.
import java.net.*;
import java.util.*;

public class ClientGoiY {
    public static void main(String[] args) throws Exception {
        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz", prefix = "";
        int lo = 0, hi = 51;
        try (DatagramSocket socket = new DatagramSocket(); Scanner sc = new Scanner(System.in)) {
            socket.connect(InetAddress.getByName("localhost"), 5555);
            socket.setSoTimeout(1000);
            while (true) {
                int mid = (lo + hi + 1) / 2;
                String hint = prefix.length() == 30 ? prefix
                    : prefix + a.charAt(mid) + "A".repeat(29 - prefix.length());
                System.out.println("Goi y: " + hint + " (Enter de dung)");
                if (!sc.hasNextLine()) break;
                String y = sc.nextLine();
                if (y.isEmpty()) y = hint;
                byte[] data = y.getBytes("UTF-8");
                if (data.length > 2048) { System.out.println("Toi da 2048 byte"); continue; }
                socket.send(new DatagramPacket(data, data.length));
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                String reply = new String(p.getData(), 0, p.getLength(), "UTF-8");
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
                if (prefix.length() < 30) {
                    if (reply.equals(">") && hint.compareTo(y) >= 0) hi = mid - 1;
                    if (reply.equals("<") && hint.compareTo(y) <= 0) lo = mid;
                    if (lo == hi) { prefix += a.charAt(lo); lo = 0; hi = 51; }
                }
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
~~~

prefix là phần đầu đã xác định; lo/hi là khoảng ký tự tiếp theo trong a. mid dùng làm mốc, đuôi đệm A là chữ nhỏ nhất. y>x thì thu phía trên khi phản hồi đủ để kết luận về hint; y<x thì nâng phía dưới. Hai điều kiện hint.compareTo(y) giữ lại để nhập tay khác hint không làm cập nhật sai khoảng. Khi lo==hi thì chốt một ký tự, tìm ký tự tiếp.

"A".repeat(k) là hàm có sẵn từ Java11, tạo k chữ A; repo dùng Java17. Nếu muốn viết theo vòng lặp quen thuộc, sau khi ghép prefix và ký tự giữa có thể dùng while (hint.length() < 30) hint += "A"; cùng tác dụng, không phải hàm xử lý tự định nghĩa.

## Những dòng cần hiểu

- receive(p) đợi một gói và điền data/length/IP/port nguồn; không tạo kết nối.
- send gửi nội dung tới đích, không đợi phản hồi và không cần flush.
- new String(...,0,p.getLength(),"UTF-8") chỉ đọc byte thực nhận.
- Map bắt buộc nếu nhiều Client có x riêng; không thay bằng một x chung ngoài vòng lặp.
- Timeout1000ms chỉ giới hạn chờ đọc, không bảo đảm Server phản hồi dưới1s. Server chỉ kiểm tra/so sánh ngắn, không sleep.
- Bản ngắn: request nối tiếp, không tự retry, mỗi y tối đa2048 byte. UDP có thể mất/trễ/trùng; khi cần chống nhầm lượt/retry phải thêm mã phiên/request và lưu kết quả cuối.
- Thắng xóa peer; Client tắt giữa ván không có EOF để Server tự biết, bản học giấy chưa có hết hạn phiên.

Không chạy hay biên dịch trong lần sửa này. Với đúng câu2 của đề, ưu tiên học phần mô tả ở README, không bắt buộc thuộc toàn bộ ClientGoiY UDP.
