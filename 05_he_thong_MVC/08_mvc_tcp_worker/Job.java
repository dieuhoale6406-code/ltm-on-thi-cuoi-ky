// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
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
