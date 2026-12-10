// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
public class Demo {
    public static void main(String[] args) throws Exception {
        try (JobService service = new JobService()) {
            long start = System.nanoTime();
            JobService.Job job = service.submit("alice", "xin chao");
            System.out.println("Trả ngay jobId=" + job.id + ", mất " + (System.nanoTime()-start)/1_000_000 + "ms");
            while (!job.state.equals("DONE") && !job.state.equals("FAILED")) {
                System.out.println("GET status: " + job.state); Thread.sleep(300);
            }
            System.out.println(job.state + " " + job.result);
            System.out.println("Bob xem được không? " + (service.find(job.id, "bob") != null));
        }
    }
}
