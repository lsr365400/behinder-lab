import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;

/** ASHX FileOperation 上传/下载/删除 实测 */
public class WireAshx4 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", "aspx"); sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String remote = "C:/inetpub/wwwroot/zzup.txt";
        String local = "C:/tmp_ashx/dl_" + System.currentTimeMillis() + ".txt";
        byte[] content = "HELLO-UPLOAD-123".getBytes("UTF-8");
        try { System.out.println("[1] upload: " + svc.uploadFile(remote, content)); }
        catch (Throwable t) { System.out.println("[1] upload ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try { System.out.println("[2] list has zzup: " + svc.listFiles("C:/inetpub/wwwroot").toString().contains("zzup")); }
        catch (Throwable t) { System.out.println("[2] list ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try {
            svc.downloadFile(remote, local);
            byte[] got = Files.readAllBytes(Paths.get(local));
            System.out.println("[3] download len=" + got.length + " match=" + java.util.Arrays.equals(got, content));
        } catch (Throwable t) { System.out.println("[3] download ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try { System.out.println("[4] delete: " + svc.deleteFile(remote)); }
        catch (Throwable t) { System.out.println("[4] delete ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
    }
}
