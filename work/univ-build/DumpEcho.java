import net.rebeyond.behinder.core.CustomCryptor;
import net.rebeyond.behinder.core.Params;
import java.util.*;

/** dump ShellService 实际会发送的 JSP payload（注入参数 + 随机类名后） */
public class DumpEcho {
    public static void main(String[] a) throws Exception {
        CustomCryptor cc = new CustomCryptor(41, "e45e329feb5d925b");
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("content", "HELLO123");
        byte[] bincls = Params.getParamedClass("Echo", params, cc.getTransProtocol("jsp"));
        java.nio.file.Files.write(java.nio.file.Paths.get(a[0]), bincls);
        System.out.println("paramed class len=" + bincls.length + " -> " + a[0]);
    }
}
