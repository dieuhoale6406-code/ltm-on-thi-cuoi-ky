import java.net.*;
public class Client {
    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555); socket.setSoTimeout(1500);
            socket.send(new DatagramPacket(new byte[]{1}, 1));
            FramePackets.Assembler assembler = new FramePackets.Assembler();
            long deadline = System.nanoTime() + 2_000_000_000L;
            while (System.nanoTime() < deadline) {
                DatagramPacket p = new DatagramPacket(new byte[1020], 1020); socket.receive(p);
                byte[] frame = assembler.accept(p.getData(), p.getLength());
                if (frame != null) {
                    for (int i = 0; i < frame.length; i++)
                        if (frame[i] != (byte)(i % 251)) throw new AssertionError("Ghép sai");
                    System.out.println("Ghép đúng " + frame.length + " byte, bỏ gói trùng"); return;
                }
            }
            System.out.println("Hết hạn frame");
        } catch (SocketTimeoutException e) { System.out.println("Thiếu gói: bỏ frame"); }
    }
}
