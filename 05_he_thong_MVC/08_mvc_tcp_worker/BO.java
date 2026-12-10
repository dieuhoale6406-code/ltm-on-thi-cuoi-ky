// NGUON: Code on tap tu bien soan theo khung BO Thread/queue; khong phai nguyen van thay.
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BO extends Thread {
    private static final BlockingQueue<Job> queue = new LinkedBlockingQueue<>();
    private static final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final String host;
    private final int port;
    public BO(String host, int port) { this.host = host; this.port = port; }

    public static Job submit(long n) {
        if (n < 0 || n > 1_000_000_000L) throw new IllegalArgumentException();
        Job job = new Job(n);
        jobs.put(job.id, job);
        queue.add(job);
        return job;
    }

    public void run() {
        while (!isInterrupted()) {
            try {
                Job job = queue.take();
                job.state = "RUNNING";
                try (Socket s = new Socket(host, port)) {
                    s.setSoTimeout(240000);
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                    dos.writeLong(job.input);
                    dos.flush();
                    job.result = Long.toString(dis.readLong());
                    job.state = "DONE";
                } catch (Exception e) {
                    job.result = "Worker loi";
                    job.state = "FAILED";
                }
            } catch (InterruptedException e) { interrupt(); }
        }
    }

    public static Job find(String id) {
        return id == null ? null : jobs.get(id);
    }
}
