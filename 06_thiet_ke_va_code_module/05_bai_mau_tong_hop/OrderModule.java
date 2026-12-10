// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
public class OrderModule {
    private int stock = 1;
    public synchronized boolean buy(int quantity) {
        if (quantity <= 0 || quantity > stock) return false;
        stock -= quantity;
        return true;
    }
    public static void main(String[] args) {
        OrderModule shop = new OrderModule();
        for (int i = 0; i < 2; i++) {
            new Thread() {
                public void run() {
                    System.out.println(shop.buy(1) ? "Mua thanh cong" : "Het hang");
                }
            }.start();
        }
    }
}
