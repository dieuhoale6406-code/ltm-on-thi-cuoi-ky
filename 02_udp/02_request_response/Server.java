import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p); // 1. Nhận gói.

                String str = new String(p.getData(), 0, p.getLength(), "UTF-8");
                String ketQua = str.toUpperCase(); // 2. Xử lý ngay trong main.
                byte[] data = ketQua.getBytes("UTF-8");

                DatagramPacket reply = new DatagramPacket(data, data.length,
                        p.getAddress(), p.getPort());
                socket.send(reply); // 3. Trả về đúng máy/cổng vừa gửi.
            }
        }
    }
}
