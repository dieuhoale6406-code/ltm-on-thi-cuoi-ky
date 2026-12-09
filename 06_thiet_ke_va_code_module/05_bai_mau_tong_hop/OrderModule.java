public class OrderModule {
    private int stock=1;
    public synchronized boolean buy(int quantity) {
        if(quantity<=0 || quantity>stock) return false;
        stock-=quantity;return true;
    }
    public static void main(String[] args)throws Exception {
        OrderModule shop=new OrderModule();
        Runnable buy=()->System.out.println(shop.buy(1)?"Mua thanh cong":"Het hang");
        Thread a=new Thread(buy),b=new Thread(buy);a.start();b.start();a.join();b.join();
    }
}
