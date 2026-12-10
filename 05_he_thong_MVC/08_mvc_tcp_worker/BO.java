import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// Business Object: quản lý job, chọn worker và mở thread nền.
public class BO {
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final List<InetSocketAddress> workers;
    private int running; // Tối đa 4 việc đang chạy.
    private int nextWorker;

    public BO(List<InetSocketAddress> workers) {
        if (workers.isEmpty()) throw new IllegalArgumentException("Can it nhat mot worker");
        this.workers = List.copyOf(workers);
    }

    public synchronized Job submit(long input) {
        if (input < 0 || input > 1_000_000_000L) throw new IllegalArgumentException("Sai mien input");
        // Demo không có hàng đợi: hết slot thì báo bận, không tạo vô hạn thread.
        if (jobs.size() >= 100 || running >= 4) {
            throw new RejectedExecutionException("Server ban hoac kho ket qua day");
        }

        InetSocketAddress worker = workers.get(nextWorker);
        nextWorker = (nextWorker + 1) % workers.size(); // Luân phiên, không đo tải thực.
        Job job = new Job(input, worker.getHostString() + ":" + worker.getPort());
        jobs.put(job.id, job);

        running++;
        Thread background = new Thread() {
            public void run() {
                job.state = "RUNNING";
                try {
                    long answer;
                    // TCP Client nằm ngay trong thread của BO, không gọi hàm phụ.
                    try (Socket socket = new Socket()) {
                        socket.connect(worker, 3000);
                        socket.setSoTimeout(10000);
                        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                        DataInputStream in = new DataInputStream(socket.getInputStream());
                        out.writeLong(input);
                        out.flush();
                        if (!in.readBoolean()) throw new IOException(in.readUTF());
                        answer = in.readLong();
                    }
                    job.result = Long.toString(answer); // Lưu kết quả trước khi báo DONE.
                    job.state = "DONE";
                } catch (Exception e) {
                    job.result = "Khong nhan duoc ket qua tu worker";
                    job.state = "FAILED";
                    System.err.println("Job " + job.id + ": " + e.getMessage());
                } finally {
                    synchronized (BO.this) { running--; }
                }
            }
        };

        try {
            background.start(); // Không gọi run(), join() hoặc chờ kết quả ở đây.
        } catch (RuntimeException e) {
            jobs.remove(job.id);
            synchronized (BO.this) { running--; }
            throw e;
        }
        return job; // Request ban đầu có thể kết thúc ngay.
    }

    public Job find(String id) {
        return jobs.get(id);
    }
}
