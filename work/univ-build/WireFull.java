import net.rebeyond.behinder.core.ShellService;
import org.json.JSONObject;
import java.nio.file.*;

/** 基础功能全量：连接/命令/列表/建文件/建目录/上传/下载/重命名/压缩/删除/BasicInfo */
public class WireFull {
    public static void main(String[] a) throws Exception {
        String url = a[0], type = a[1], pass = a[2]; int proto = Integer.parseInt(a[3]);
        String base = a[4];   // 远端目录前缀，如 C:/inetpub/wwwroot/
        JSONObject sh = new JSONObject();
        sh.put("url", url); sh.put("type", type); sh.put("password", pass);
        sh.put("transProtocolId", proto); sh.put("id", 0); sh.put("headers", "");
        ShellService svc = new ShellService(sh);
        String f = base + "zzfull.txt", d = base + "zzdir";
        String local = "C:/tmp_ashx/full_" + System.currentTimeMillis();
        byte[] content = "FULL-FUNC-TEST".getBytes("UTF-8");
        int ok = 0, total = 0;
        total++; try { boolean c = svc.doConnect(); System.out.println("connect=" + c); if (c) ok++; } catch (Throwable t) { System.out.println("connect ERR " + t); }
        total++; try { JSONObject r = svc.runCmd("echo FULL_OK", base); System.out.println("runCmd=" + r.optString("status") + "/" + r.optString("msg").trim()); if (r.optString("msg").contains("FULL_OK")) ok++; } catch (Throwable t) { System.out.println("runCmd ERR " + t); }
        total++; try { System.out.println("list=" + (svc.listFiles(base).optString("status"))); ok++; } catch (Throwable t) { System.out.println("list ERR " + t); }
        total++; try { System.out.println("createFile=" + svc.createFile(f).optString("status")); ok++; } catch (Throwable t) { System.out.println("createFile ERR " + t); }
        total++; try { System.out.println("createDir=" + svc.createDirectory(d).optString("status")); ok++; } catch (Throwable t) { System.out.println("createDir ERR " + t); }
        total++; try { System.out.println("upload=" + svc.uploadFile(f, content).optString("status")); ok++; } catch (Throwable t) { System.out.println("upload ERR " + t); }
        total++; try {
            svc.downloadFile(f, local);
            byte[] got = Files.readAllBytes(Paths.get(local));
            boolean m = java.util.Arrays.equals(got, content);
            System.out.println("download=" + m); if (m) ok++;
        } catch (Throwable t) { System.out.println("download ERR " + t); }
        total++; try { System.out.println("rename=" + svc.renameFile(f, base + "zzfull2.txt").optString("status")); ok++; } catch (Throwable t) { System.out.println("rename ERR " + t); }
        total++; try { System.out.println("compress=" + svc.compress(base + "zzfull2.txt").optString("status")); ok++; } catch (Throwable t) { System.out.println("compress ERR " + t); }
        total++; try { System.out.println("basicInfo=" + svc.getBasicInfo("x").optString("status")); ok++; } catch (Throwable t) { System.out.println("basicInfo ERR " + t); }
        try { svc.deleteFile(base + "zzfull2.txt"); svc.deleteFile(base + "zzfull2.txt.zip"); svc.deleteFile(d); } catch (Throwable t) { System.out.println("cleanup ERR " + t); }
        System.out.println("SUMMARY " + ok + "/" + total);
    }
}
