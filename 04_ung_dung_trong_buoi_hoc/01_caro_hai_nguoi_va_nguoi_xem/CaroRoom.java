import java.io.*;
import java.util.*;
public class CaroRoom {
    private final int[][] board = new int[15][15];
    private final Map<DataOutputStream, Integer> clients = new LinkedHashMap<>();
    private int turn = 1;
    private boolean ended;
    public synchronized void join(DataOutputStream out, boolean watch) throws IOException {
        int role = 0;
        if (!watch) {
            if (!clients.containsValue(1)) role = 1;
            else if (!clients.containsValue(2)) role = 2;
        }
        out.writeUTF("ROLE " + role); // 0: xem, 1: X, 2: O.
        StringBuilder snapshot = new StringBuilder("BOARD ");
        for (int[] row : board) for (int cell : row) snapshot.append(".XO".charAt(cell));
        out.writeUTF(snapshot.toString());
        out.writeUTF("TURN " + turn + " ENDED " + ended); out.flush();
        clients.put(out, role);
    }
    public synchronized void leave(DataOutputStream out) { clients.remove(out); }
    public synchronized void move(DataOutputStream out, int x, int y) throws IOException {
        int role = clients.getOrDefault(out, 0);
        if (ended || role == 0 || role != turn || !clients.containsValue(1) || !clients.containsValue(2)
                || x < 0 || y < 0 || x >= 15 || y >= 15 || board[y][x] != 0) {
            out.writeUTF("ERROR Nuoc di khong hop le"); out.flush(); return;
        }
        board[y][x] = role;
        ended = win(x, y, role);
        turn = 3 - turn;
        broadcast("MOVE " + role + " " + x + " " + y);
        if (ended) broadcast("WIN " + role);
        else broadcast("TURN " + turn);
    }
    private int count(int x, int y, int dx, int dy, int role) {
        int result = 0;
        for (x += dx, y += dy; x >= 0 && y >= 0 && x < 15 && y < 15 && board[y][x] == role; x += dx, y += dy) result++;
        return result;
    }
    private boolean win(int x, int y, int role) {
        for (int[] d : new int[][]{{1,0},{0,1},{1,1},{1,-1}})
            if (1 + count(x,y,d[0],d[1],role) + count(x,y,-d[0],-d[1],role) >= 5) return true;
        return false;
    }
    private void broadcast(String message) {
        Iterator<DataOutputStream> it = clients.keySet().iterator();
        while (it.hasNext()) {
            try { DataOutputStream out = it.next(); out.writeUTF(message); out.flush(); }
            catch (IOException e) { it.remove(); }
        }
    }
}
