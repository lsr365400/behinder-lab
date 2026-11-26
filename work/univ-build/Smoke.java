import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/**
 * UniversalTranslator 冒烟测试：脱离 GUI 直接驱动 ShellService。
 * 用法: java -cp "Behinder.jar;<build>" Smoke <url> <type> <xuniversal>
 */
public class Smoke {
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
        System.out.println("[1] doConnect = " + svc.doConnect());
        JSONObject bi = svc.getBasicInfo("x");
        System.out.println("[2] BasicInfo: osInfo=" + bi.getString("osInfo") + " currentPath=" + bi.getString("currentPath")
            + " arch=" + bi.getString("arch") + " driveList=" + bi.getString("driveList"));
        JSONObject r = svc.runCmd("whoami", bi.getString("currentPath"));
        System.out.println("[3] runCmd whoami: status=" + r.getString("status"));
        System.out.println("    msg=" + r.getString("msg").trim());
        JSONObject r2 = svc.runCmd("dir /b C:\\ && echo && whoami /priv | findstr SeDebug", "C:/");
        System.out.println("[4] runCmd dir: status=" + r2.getString("status") + " len=" + r2.getString("msg").length());
    }
}
