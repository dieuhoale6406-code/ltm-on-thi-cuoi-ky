import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000);
            String str = args.length == 0 ? "Xin chào" : args[0];
            byte[] data = str.getBytes("UTF-8");
            DatagramPacket p = new DatagramPacket(data, data.length,
                    InetAddress.getByName("localhost"), 5555);
            socket.send(p);

            DatagramPacket reply = new DatagramPacket(new byte[2048], 2048);
            socket.receive(reply);
            String ketQua = new String(reply.getData(), 0, reply.getLength(), "UTF-8");
            System.out.println(ketQua);
        } catch (SocketTimeoutException e) {
            System.out.println("TIMEOUT");
        }
    }
}
