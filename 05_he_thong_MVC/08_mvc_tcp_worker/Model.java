// Nghiệp vụ lớn nằm ở Worker, không chạy trực tiếp trong Controller.
public class Model {
    public static long solve(long n) throws InterruptedException {
        if (n < 0 || n > 1_000_000_000L) {
            throw new IllegalArgumentException("n phai tu 0 den 10^9");
        }
        Thread.sleep(3000); // Giả lập việc lâu; demo 3s thay vì vài phút.
        return n * n;       // Phép bình phương chỉ để kết quả dễ đối chiếu.
    }
}
