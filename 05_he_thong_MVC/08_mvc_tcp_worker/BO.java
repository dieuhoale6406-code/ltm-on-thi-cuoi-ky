import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.*;

// Business Object: quản lý job, chọn worker và mở thread nền.
public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private final Semaphore slots = new Semaphore(4); // Tối đa 4 việc đang chạy.
    private int nextWorker;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty()) throw new IllegalArgumentException("Can it nhat mot worker");
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long input) {
        if (input < 0 || input > 1_000_000_000L) throw new IllegalArgumentException("Sai mien input");
        // Demo không có hàng đợi: hết slot thì báo bận, không tạo vô hạn thread.
        if (jobs.size() >= 100 || !slots.tryAcquire()) {
            throw new RejectedExecutionException("Server ban hoac kho ket qua day");
        }

        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size(); // Luân phiên, không đo tải thực.
        Job job = new Job(input, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);

        Thread background = new Thread(() -> {
            job.state = "RUNNING";
            try {
                long answer = TCPWorkerClient.solve(worker, input);
                job.result = Long.toString(answer); // Lưu kết quả trước khi báo DONE.
                job.state = "DONE";
            } catch (Exception e) {
                job.result = "Khong nhan duoc ket qua tu worker";
                job.state = "FAILED";
                System.err.println("Job " + job.id + ": " + e.getMessage());
            } finally {
                slots.release();
            }
        }, "bo-" + job.id);

        try {
            background.start(); // Không gọi run(), join() hoặc chờ kết quả ở đây.
        } catch (RuntimeException e) {
            jobs.remove(job.id);
            slots.release();
            throw e;
        }
        return job; // Request ban đầu có thể kết thúc ngay.
    }

    public Job find(String id) {
        return jobs.get(id);
    }
}
