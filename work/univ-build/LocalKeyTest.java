import net.rebeyond.behinder.core.CustomCryptor;
import net.rebeyond.behinder.core.Params;
import java.util.*;

public class LocalKeyTest {
    public static void main(String[] a) throws Exception {
        String key = "a06b3f422941428d";  // md5("MyPass2026")[:16]
        CustomCryptor cc = new CustomCryptor(41, key);
        System.out.println("[1] verify(ECB symmetric) = " + cc.verify());
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("content", "HELLO");
        byte[] cls = Params.getParamedClass("Echo", params, cc.getTransProtocol("jsp"));
        String s = new String(cls, "ISO-8859-1");
        System.out.println("[2] payload injected with custom key = " + s.contains(key));
        System.out.println("[3] payload residual __KEY__ = " + s.contains("__KEY__"));
    }
}
