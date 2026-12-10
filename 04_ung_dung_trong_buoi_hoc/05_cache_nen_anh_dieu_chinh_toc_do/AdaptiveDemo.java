// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
public class AdaptiveDemo {
    public static void main(String[] args) {
        byte[] anhLon = new byte[100000];
        byte[] anhNho = new byte[12000];
        long bangThong = 200000; // byte/giây, giả định đã đo.
        int fps = 10;

        byte[] anhGui;
        if (anhLon.length <= bangThong / fps) anhGui = anhLon;
        else anhGui = anhNho;
        System.out.println("So byte gui moi frame: " + anhGui.length);
    }
}
