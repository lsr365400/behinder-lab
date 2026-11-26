import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class Diag {
    public static void main(String[] args) throws Exception {
        Class<?> ut = Class.forName("net.rebeyond.behinder.core.UniversalTranslator");
        Method runPhp = ut.getDeclaredMethod("runPhp", String.class, String.class, String.class, Map.class);
        runPhp.setAccessible(true);
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("X-Universal", "php");
        String url = args[0];
        String code = args.length > 1 ? args[1] : "echo 'PONGKABA2OK';";
        try {
            String out = (String)runPhp.invoke(null, url, code, "e45e329feb5d925ba2cd07e936ae862b", headers);
            System.out.println("OUT=[" + out + "]");
        } catch (Exception e) {
            System.out.println("ERR " + e.getCause());
        }
    }
}
