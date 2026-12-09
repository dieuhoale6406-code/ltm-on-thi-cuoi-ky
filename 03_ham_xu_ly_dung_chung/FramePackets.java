import java.nio.*;
import java.util.*;
public class FramePackets {
    public static final int CHUNK = 1000, HEADER = 20, MAX = 2_000_000;
    // Header: frameId(long), frameLength(int), partIndex(int), partCount(int).
    public static List<byte[]> split(long id, byte[] frame) {
        if (frame.length == 0 || frame.length > MAX) throw new IllegalArgumentException();
        int count = (frame.length + CHUNK - 1) / CHUNK;
        List<byte[]> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int len = Math.min(CHUNK, frame.length - i * CHUNK);
            ByteBuffer b = ByteBuffer.allocate(HEADER + len);
            b.putLong(id).putInt(frame.length).putInt(i).putInt(count);
            b.put(frame, i * CHUNK, len);
            result.add(b.array());
        }
        return result;
    }
    public static class Assembler {
        long id = Long.MIN_VALUE, started;
        byte[] data;
        boolean[] seen;
        int received;
        // Mỗi peer dùng một assembler; chỉ giữ frame mới nhất, bỏ frame thiếu sau 1s.
        public byte[] accept(byte[] packet, int length) {
            if (length < HEADER) return null;
            ByteBuffer b = ByteBuffer.wrap(packet, 0, length);
            long fid = b.getLong(); int len = b.getInt(), index = b.getInt(), count = b.getInt();
            if (len <= 0 || len > MAX || count != (len + CHUNK - 1) / CHUNK
                    || index < 0 || index >= count) return null;
            int payload = Math.min(CHUNK, len - index * CHUNK);
            if (length != HEADER + payload || fid < id) return null;
            long now = System.nanoTime();
            if (fid > id) {
                id = fid; data = new byte[len]; seen = new boolean[count]; received = 0; started = now;
            }
            if (data == null) return null; // Frame đã xong hoặc hết hạn; không nhận lại bản trùng.
            if (now - started > 1_000_000_000L) { data = null; seen = null; return null; }
            if (data.length != len || seen.length != count || seen[index]) return null;
            b.get(data, index * CHUNK, payload); seen[index] = true; received++;
            if (received != count) return null;
            byte[] complete = data; data = null; seen = null;
            return complete;
        }
    }
}
