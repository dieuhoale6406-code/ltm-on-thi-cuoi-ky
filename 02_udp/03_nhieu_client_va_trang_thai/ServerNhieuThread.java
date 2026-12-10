// NGUON: Vi du on tap do toi bo sung theo yeu cau cua ban, khong phai code nguyen van cua thay.
import java.net.*;
public class ServerNhieuThread {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(5555)) {
            while (true) {
                DatagramPacket p = new DatagramPacket(new byte[2048], 2048);
                socket.receive(p);
                new Thread() {
                    public void run() {
                        try {
                            Thread.sleep(1000); // Gia lap xu ly lau; chi in hoa thi bo dong nay.
                            byte[] data = new String(p.getData(), 0, p.getLength(), "UTF-8")
                                    .toUpperCase().getBytes("UTF-8");
                            socket.send(new DatagramPacket(data, data.length, p.getAddress(), p.getPort()));
                        } catch (Exception e) {
                            System.out.println(e);
                        }
                    }
                }.start();
            }
        }
    }
}
