import java.time.*;
import java.time.format.*;
public class NgayThang {
    // uuuu + STRICT: kiểm tra ngày có thật, không tự sửa 31/02.
    static final DateTimeFormatter F = DateTimeFormatter
        .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static LocalDate parse(String s) {
        if (!s.matches("\\d{2}/\\d{2}/\\d{4}")) throw new IllegalArgumentException();
        LocalDate d = LocalDate.parse(s, F);
        if (d.getYear() < 1) throw new IllegalArgumentException();
        return d;
    }
    public static String congBayNgay(String s) {
        try { return parse(s).plusDays(7).format(F); }
        catch (RuntimeException e) { return LocalDate.now().format(F); }
    }
    public static String ngayTuyetVoi(String s) {
        try {
            LocalDate d = parse(s);
            return SoNguyenTo.isPrime(d.getDayOfMonth())
                && SoNguyenTo.isPrime(d.getMonthValue())
                && SoNguyenTo.isPrime(d.getYear())
                ? "Day la 1 ngay tuyet voi" : "Ngay binh thuong";
        } catch (RuntimeException e) { return "Khong dung dinh dang"; }
    }
}
