import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;

/** PHP FileOperation 上传/下载/删除 实测 */
public class WirePhp3 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", "php"); sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String remote = "C:/phpstudy_pro/WWW/zzup_php.txt";
        String local = "C:/tmp_ashx/dl_php_" + System.currentTimeMillis() + ".txt";
        byte[] content = "PHP-UPLOAD-456".getBytes("UTF-8");
        try { System.out.println("[1] upload: " + svc.uploadFile(remote, content)); }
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
