# Code viết tay — bản ngắn theo mẫu bạn gửi

Source do tôi biên soạn. Mỗi bài tự chứa code; đọc README để biết yêu cầu đề.

Client.java là bản cơ bản, ClientGoiY.java mới có phần gợi ý để đáp ứng điều kiện điểm tối đa.

## Server.java
```java
// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
import java.net.*;
import java.io.*;
import java.util.Random;
public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (s) {
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
                        String x = "";
                        Random r = new Random();
                        for (int i = 0; i < 30; i++) x += a.charAt(r.nextInt(a.length()));
                        while (true) {
                            String y = dis.readUTF();
                            if (!y.matches("[A-Za-z]+")) dos.writeUTF("Khong dung dinh dang");
                            else if (y.compareTo(x) > 0) dos.writeUTF(">");
                            else if (y.compareTo(x) < 0) dos.writeUTF("<");
                            else {
                                dos.writeUTF("Chuc mung vi da doan dung");
                                dos.flush();
                                break;
                            }
                            dos.flush();
                        }
                    } catch (Exception e) { System.out.println(e); }
                }).start();
            }
        }
    }
}
```

## Client.java
```java
// NGUON: Ban on tap rut gon theo mau ban gui; khong phai code nguyen van cua thay.
// BAN CO BAN: chua co goi y; doc them ClientGoiY.java de dap ung phan goi y cua de.
import java.net.*;
import java.io.*;
import java.util.Scanner;
public class Client {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("localhost", 5000); Scanner sc = new Scanner(System.in)) {
            s.setSoTimeout(1000);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            while (sc.hasNextLine()) {
                dos.writeUTF(sc.nextLine());
                dos.flush();
                String reply = dis.readUTF();
                System.out.println(reply);
                if (reply.equals("Chuc mung vi da doan dung")) break;
            }
        } catch (SocketTimeoutException e) { System.out.println("Timeout!"); }
    }
}
```
