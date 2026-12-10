// NGUON: Code on tap tu bien soan theo khung BO Thread/queue; khong phai nguyen van thay.
import java.util.UUID;

public class Job {
    public final String id = UUID.randomUUID().toString();
    public final long input;
    public volatile String state = "PENDING", result = "";
    public Job(long input) { this.input = input; }
}
