// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// Dùng cùng Server/CaroRoom của bài này; không đổi giao thức.
public class ClientGUI extends JFrame implements Runnable, ActionListener {
    final Socket s;
    final DataInputStream dis;
    final DataOutputStream dos;
    JButton[][] cells = new JButton[15][15];
    JLabel status = new JLabel("Cho cap vai: 1=X, 2=O, 0=nguoi xem");
    int role;

    ClientGUI(Socket s) throws IOException {
        this.s = s;
        dis = new DataInputStream(s.getInputStream());
        dos = new DataOutputStream(s.getOutputStream());
        setTitle("Caro TCP");
        setSize(650, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(status, BorderLayout.NORTH);
        JPanel board = new JPanel(new GridLayout(15, 15));
        for (int y = 0; y < 15; y++) {
            for (int x = 0; x < 15; x++) {
                cells[y][x] = new JButton();
                cells[y][x].setMargin(new Insets(0, 0, 0, 0));
                cells[y][x].setActionCommand("MOVE " + x + " " + y);
                cells[y][x].addActionListener(this);
                board.add(cells[y][x]);
            }
        }
        add(board);
        setVisible(true);
    }

    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 4567);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try { new Thread(new ClientGUI(s)).start(); }
                catch (IOException e) {
                    try { s.close(); }
                    catch (IOException closeError) { System.out.println(closeError); }
                    System.out.println(e);
                }
            }
        });
    }

    // Callback giao diện: gửi yêu cầu, server mới là nơi quyết định nước đi hợp lệ.
    public void actionPerformed(ActionEvent e) {
        if (role == 0) return;
        try {
            dos.writeUTF(e.getActionCommand());
            dos.flush();
        } catch (IOException error) { status.setText("Mat ket noi"); }
    }

    public void run() {
        try (s) {
            while (true) {
                String message = dis.readUTF();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        String[] a = message.split(" ");
                        if (a[0].equals("ROLE")) {
                            role = Integer.parseInt(a[1]);
                            setTitle("Caro TCP - " + (role == 0 ? "Nguoi xem" : role == 1 ? "X" : "O"));
                        } else if (a[0].equals("BOARD")) {
                            for (int y = 0; y < 15; y++) {
                                for (int x = 0; x < 15; x++) {
                                    char c = a[1].charAt(y * 15 + x);
                                    cells[y][x].setText(c == '.' ? "" : String.valueOf(c));
                                }
                            }
                        } else if (a[0].equals("MOVE")) {
                            cells[Integer.parseInt(a[3])][Integer.parseInt(a[2])]
                                    .setText(a[1].equals("1") ? "X" : "O");
                        } else {
                            status.setText(message); // TURN, WIN hoặc ERROR.
                        }
                    }
                });
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() { status.setText("Server da dong ket noi"); }
            });
        }
    }
}
