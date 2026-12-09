import java.net.*;
public class Server {
    public static void main(String[] args) throws Exception {
        CaroRoom room = new CaroRoom();
        try (ServerSocket server = new ServerSocket(4567)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> {
                    try (Socket closeWhenDone = s) { CaroConnection.serve(s, room, false); }
                    catch (Exception e) { System.out.println("Client rời đi"); }
                }).start();
            }
        }
    }
}
