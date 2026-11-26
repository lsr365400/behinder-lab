import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class Diag4 {
    public static void main(String[] args) throws Exception {
        Class<?> ut = Class.forName("net.rebeyond.behinder.core.UniversalTranslator");
        Method d = ut.getDeclaredMethod("dispatch", String.class, String.class, String.class, Map.class, String.class, Map.class);
        d.setAccessible(true);
        Map<String, String> params = new HashMap<String, String>();
        params.put("cmd", "whoami");
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("X-Universal", "php");
        try {
            Object r = d.invoke(null, args[0], "php", args.length > 1 ? args[1] : "BasicInfo", params,
                "e45e329feb5d925ba2cd07e936ae862b", headers);
            System.out.println("RAW=" + r);
        } catch (Exception e) {
            System.out.println("ERR " + e.getCause());
            e.getCause().printStackTrace();
        }
    }
}
