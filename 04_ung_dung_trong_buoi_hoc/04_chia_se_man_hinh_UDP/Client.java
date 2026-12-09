import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.swing.*;
public class Client {
    static void send(DatagramSocket s, String text) throws Exception {
        byte[] data = text.getBytes(StandardCharsets.UTF_8); s.send(new DatagramPacket(data, data.length));
    }
    public static void main(String[] args) throws Exception {
        ScreenView[] holder = new ScreenView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new ScreenView());
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("localhost"), 5555); socket.setSoTimeout(10000);
            send(socket, "Xin phep xem livestream");
            DatagramPacket reply = new DatagramPacket(new byte[100], 100); socket.receive(reply);
            if (!new String(reply.getData(), 0, reply.getLength(), StandardCharsets.UTF_8).equals("Dong y")) return;
            socket.setSoTimeout(100);
            FramePackets.Assembler assembler = new FramePackets.Assembler();
            long lastGood = System.nanoTime();
            while (System.nanoTime() - lastGood < 10_000_000_000L) {
                send(socket, "Nhan hinh anh");
                long deadline = System.nanoTime() + 100_000_000L;
                while (System.nanoTime() < deadline) {
                    try {
                        DatagramPacket p = new DatagramPacket(new byte[1020], 1020); socket.receive(p);
                        byte[] frame = assembler.accept(p.getData(), p.getLength());
                        if (frame != null) { holder[0].showFrame(frame); lastGood = System.nanoTime(); }
                    } catch (SocketTimeoutException e) { break; }
                }
            }
            System.out.println("10s không có frame hoàn chỉnh: dừng");
        } finally { SwingUtilities.invokeLater(() -> holder[0].dispose()); }
    }
}
