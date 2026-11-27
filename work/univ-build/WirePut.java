import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;

/** 用已连通的壳上传本地文件到远端 */
public class WirePut {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", a[1]); sh.put("password", a[2]);
        sh.put("transProtocolId", Integer.parseInt(a[3])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        byte[] data = Files.readAllBytes(Paths.get(a[4]));
        System.out.println(svc.uploadFile(a[5], data));
    }
}
