import java.util.UUID;

// Model dữ liệu: mỗi yêu cầu có trạng thái và kết quả riêng.
public class Job {
    public final String id = UUID.randomUUID().toString();
    public final long input;
    public final String worker;
    public volatile String state = "PENDING";
    public volatile String result = "";

    public Job(long input, String worker) {
        this.input = input;
        this.worker = worker;
    }
}
