import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** PHP/JSP BasicInfo 测试 */
public class WireBasic {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", a[1]); sh.put("password", a[2]);
        sh.put("transProtocolId", Integer.parseInt(a[3])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        JSONObject r = svc.getBasicInfo("x");
        System.out.println("keys=" + r.keySet() + " status=" + r.optString("status") + " msg=" + r.optString("msg"));
        for (String k : new String[]{"osInfo","currentPath","arch","driveList"}) {
            System.out.println("  " + k + "=" + (r.has(k) ? r.optString(k) : "MISSING"));
        }
    }
}
