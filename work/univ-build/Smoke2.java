import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

public class Smoke2 {
    public static void main(String[] args) throws Exception {
        String url = args[0];
        String type = args[1];
        String xu = args.length > 2 ? args[2] : type;
        JSONObject sh = new JSONObject();
        sh.put("url", url);
        sh.put("type", type);
        sh.put("password", "rebeyond");
        sh.put("transProtocolId", -1);
        sh.put("id", 0);
        sh.put("headers", "X-Universal: " + xu + "\n");
        ShellService svc = new ShellService(sh);

        // echo 明细诊断
        JSONObject echo = svc.echo("CONNECTTEST123");
        System.out.println("[echo] status=" + echo.optString("status") + " msg=[" + echo.optString("msg") + "]");
        System.out.println("[1] doConnect = " + svc.doConnect());

        // BasicInfo 按 GUI 双层逻辑解析
        JSONObject biRaw = svc.getBasicInfo("x");
        JSONObject bi = biRaw.has("msg") ? new JSONObject(biRaw.getString("msg")) : biRaw;
        for (String k : new String[]{"osInfo","currentPath","arch","driveList"}) {
            System.out.println("[2] " + k + " = " + (bi.has(k) ? bi.getString(k) : "<missing>"));
        }

        // Cmd
        JSONObject r = svc.runCmd("whoami", "C:/");
        System.out.println("[3] runCmd whoami: status=" + r.optString("status") + " msg=[" + r.optString("msg").trim() + "]");
        JSONObject r2 = svc.runCmd("cd /d \"C:\\\" & dir /b", "C:/");
        System.out.println("[4] runCmd dir C:\\: status=" + r2.optString("status") + " lines=" + r2.optString("msg").split("\n").length);
    }
}
