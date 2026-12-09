import java.util.*;
import java.util.concurrent.*;
public class JobService implements AutoCloseable {
    public static class Job {
        public final String id = UUID.randomUUID().toString();
        public final String owner;
        public volatile String state = "QUEUED", result = "";
        Job(String owner) { this.owner = owner; }
    }
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(10), new ThreadPoolExecutor.AbortPolicy());
    public synchronized Job submit(String owner, String input) {
        if (jobs.size() >= 200) throw new RejectedExecutionException("Kho kết quả đầy");
        Job job = new Job(owner); jobs.put(job.id, job);
        try { pool.execute(() -> {
            job.state = "RUNNING";
            try {
                job.result = solve(input); // Chỉ truyền dữ liệu đã chép, không giữ request/response.
                job.state = "DONE";       // Ghi result trước khi báo DONE.
            } catch (Exception e) {
                job.result = "Xu ly that bai"; job.state = "FAILED";
                if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            }
        }); } catch (RejectedExecutionException e) { jobs.remove(job.id); throw e; }
        return job;
    }
    static String solve(String input) throws InterruptedException {
        Thread.sleep(1500); // Giả lập hàm model tốn vài phút; demo rút còn 1.5s.
        return input.toUpperCase(Locale.ROOT);
    }
    public Job find(String id, String owner) {
        Job job = jobs.get(id);
        return job != null && job.owner.equals(owner) ? job : null;
    }
    public void close() { pool.shutdownNow(); }
}
