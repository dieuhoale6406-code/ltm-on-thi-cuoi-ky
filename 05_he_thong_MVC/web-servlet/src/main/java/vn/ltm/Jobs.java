// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
package vn.ltm;
import java.util.*;
import java.util.concurrent.*;
public class Jobs implements AutoCloseable {
    public static class Job {
        final String id = UUID.randomUUID().toString(), owner;
        volatile String state = "QUEUED", result = "";
        Job(String owner) { this.owner = owner; }
    }
    final Map<String, Job> data = new ConcurrentHashMap<>();
    final ThreadPoolExecutor pool = new ThreadPoolExecutor(2,2,0,TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(10), new ThreadPoolExecutor.AbortPolicy());
    public synchronized Job submit(String owner, String input) {
        if (data.size() >= 200) throw new RejectedExecutionException();
        Job job = new Job(owner); data.put(job.id, job);
        try { pool.execute(new Runnable() {
            public void run() {
                job.state = "RUNNING";
                try {
                    Thread.sleep(1500); job.result = input.toUpperCase(); job.state = "DONE";
                } catch (InterruptedException e) { job.state = "FAILED"; Thread.currentThread().interrupt(); }
                  catch (RuntimeException e) { job.state = "FAILED"; }
            }
        }); } catch (RejectedExecutionException e) { data.remove(job.id); throw e; }
        return job;
    }
    public Job find(String id, String owner) {
        Job j = data.get(id); return j != null && j.owner.equals(owner) ? j : null;
    }
    public void close() { pool.shutdownNow(); }
}
