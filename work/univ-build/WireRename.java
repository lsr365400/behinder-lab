import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;

/** 重命名测试：upload -> rename -> download new -> delete */
public class WireRename {
    public static void main(String[] a) throws Exception {
        JSONObject sh = new JSONObject();
        sh.put("url", a[0]); sh.put("type", a[1]); sh.put("password", a[2]);
        sh.put("transProtocolId", Integer.parseInt(a[3])); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String p1 = a[4], p2 = a[4] + ".renamed";
        byte[] content = "RENAME-TEST".getBytes("UTF-8");
        try { svc.uploadFile(p1, content); } catch (Throwable t) { System.out.println("upload ERR " + t); return; }
        try { System.out.println("rename: " + svc.renameFile(p1, p2)); }
        catch (Throwable t) { System.out.println("rename ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try {
            String local = "C:/tmp_ashx/rn_" + System.currentTimeMillis();
            svc.downloadFile(p2, local);
            byte[] got = Files.readAllBytes(Paths.get(local));
            System.out.println("verify new path: len=" + got.length + " match=" + java.util.Arrays.equals(got, content));
        } catch (Throwable t) { System.out.println("verify ERR: " + t.getClass().getSimpleName() + " " + t.getMessage()); }
        try { svc.deleteFile(p2); } catch (Throwable t) { System.out.println("cleanup ERR " + t); }
    }
}
