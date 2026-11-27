import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;
import java.util.Random;

/** ASHX 大文件分块上传（useBlock=true）+ 回读校验 */
public class WireAshx6 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", "aspx"); sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String remote = "C:/inetpub/wwwroot/zzbig.bin";
        String local = "C:/tmp_ashx/dl_big_" + System.currentTimeMillis() + ".bin";
        byte[] content = new byte[1024 * 1024 + 123];
        new Random(7).nextBytes(content);
        long t0 = System.currentTimeMillis();
        try { System.out.println("[1] blockUpload: " + svc.uploadFile(remote, content, true) + " (" + (System.currentTimeMillis()-t0) + "ms)"); }
        catch (Throwable t) { System.out.println("[1] upload ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try {
            svc.downloadFile(remote, local);
            byte[] got = Files.readAllBytes(Paths.get(local));
            System.out.println("[2] download len=" + got.length + " match=" + java.util.Arrays.equals(got, content));
        } catch (Throwable t) { System.out.println("[2] download ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try { System.out.println("[3] delete: " + svc.deleteFile(remote)); }
        catch (Throwable t) { System.out.println("[3] delete ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
    }
}
