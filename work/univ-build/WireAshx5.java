import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** ASHX BasicInfo 契约测试 */
public class WireAshx5 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", "aspx"); sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        JSONObject r = svc.getBasicInfo("x");
        System.out.println("keys=" + r.keySet());
        for (String k : new String[]{"basicInfo","driveList","currentPath","osInfo","arch","localIp","status","msg"}) {
            if (r.has(k)) {
                String v = r.optString(k);
                System.out.println("  " + k + "=" + (v.length() > 60 ? v.substring(0, 60) + "..." : v));
            } else {
                System.out.println("  " + k + "=MISSING");
            }
        }
    }
}
