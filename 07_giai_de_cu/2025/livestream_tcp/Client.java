import java.io.*;
import java.net.*;
import javax.swing.*;
public class Client {
    public static void main(String[] args) throws Exception {
        ScreenView[] holder = new ScreenView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new ScreenView());
        try (Socket s = new Socket("localhost", 5555)) {
            s.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            out.writeUTF("Please livestream"); out.flush();
            if (!in.readUTF().equals("OK")) return;
            while (true) {
                out.writeUTF("Get Video"); out.flush();
                int len = in.readInt();
                if (len < 0 || len > 10_000_000) throw new IOException("Frame quá lớn");
                byte[] bytes = new byte[len]; in.readFully(bytes);
                if (len > 0) holder[0].showFrame(bytes);
                Thread.sleep(100);
            }
        } catch (IOException e) { System.out.println("Kết thúc: " + e.getMessage()); }
        finally { SwingUtilities.invokeLater(() -> holder[0].dispose()); }
    }
}
