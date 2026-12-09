public class AdaptiveDemo {
    static byte[] choose(ScreenFrames.Frame frame, long bytesPerSecond, int fps) {
        if (fps <= 0) throw new IllegalArgumentException();
        return frame.full().length <= bytesPerSecond / fps ? frame.full() : frame.small();
    }
    public static void main(String[] args) {
        ScreenFrames.Frame frame = new ScreenFrames.Frame(1, new byte[100000], new byte[12000]);
        System.out.println("Mạng chậm: " + choose(frame,200000,10).length);
        System.out.println("Mạng nhanh: " + choose(frame,2000000,10).length);
    }
}
