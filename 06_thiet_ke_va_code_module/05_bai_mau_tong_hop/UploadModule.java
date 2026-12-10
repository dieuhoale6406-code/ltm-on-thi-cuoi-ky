// NGUON: Source on tap do toi bien soan, khong phai code nguyen van cua thay.
// Chi tiet nguon va phan tu them: NGUON_VA_PHAN_BO_SUNG.md (goc repo).
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
public class UploadModule {
    public static Path save(InputStream input, Path folder) throws IOException {
        Files.createDirectories(folder);
        Path file=folder.resolve(UUID.randomUUID()+".bin");
        try (OutputStream out=Files.newOutputStream(file,StandardOpenOption.CREATE_NEW)) {
            byte[] buffer=new byte[4096]; long total=0; int n;
            while((n=input.read(buffer))!=-1) {
                total+=n;if(total>1_000_000) throw new IOException("File qua lon");
                out.write(buffer,0,n);
            }
            return file;
        } catch(IOException e) { Files.deleteIfExists(file);throw e; }
    }
}
