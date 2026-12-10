
// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private int nextWorker, running;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty())
            throw new IllegalArgumentException("Can it nhat mot worker");
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L)
            throw new IllegalArgumentException("Sai input");
        if (jobs.size() >= 100 || running >= 4)
            throw new RejectedExecutionException("BUSY");
        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size();
        Job job = new Job(n, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);
        running++;
        try {
            new Thread() {
                public void run() {
                    job.state = "RUNNING";
                    try (Socket s = new Socket()) {
                        s.connect(worker, 3000);
                        s.setSoTimeout(240000); // Chờ đọc tối đa 4 phút; demo solve chỉ mất 3 giây.
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        dos.writeLong(n);
                        dos.flush();
                        job.result = Long.toString(dis.readLong());
                        job.state = "DONE";
                    } catch (Exception e) {
                        job.result = "Worker loi";
                        job.state = "FAILED";
                    } finally {
                        synchronized (BO.this) {
                            running--;
                        }
                    }
                }
            }.start();
        } catch (RuntimeException e) {
            jobs.remove(job.id);
            running--;
            throw e;
        }
        return job; // Không chờ thread nền, không join().
    }

    public Job find(String id) {
        if (id == null || id.isEmpty())
            return null;
        return jobs.get(id);
    }
}
