// NGUON: Code on tap tu bien soan theo loi dan cua thay; khong phai code nguyen van.
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private int nextWorker;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty()) throw new IllegalArgumentException();
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L) throw new IllegalArgumentException();
        if (jobs.size() >= 100) throw new RejectedExecutionException();
        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size();
        Job job = new Job(n, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);
        new Thread(() -> {
            job.state = "RUNNING";
            try (Socket s = new Socket()) {
                s.connect(worker, 3000);
                s.setSoTimeout(240000);
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                dos.writeLong(n);
                dos.flush();
                job.result = Long.toString(dis.readLong());
                job.state = "DONE";
            } catch (Exception e) {
                job.result = "Worker loi";
                job.state = "FAILED";
            }
        }).start();
        return job;
    }

    public Job find(String id) {
        return id == null ? null : jobs.get(id);
    }
}
