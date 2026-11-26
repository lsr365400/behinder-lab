import java.lang.reflect.Method;
import java.nio.file.*;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;

public class GenWrite {
    public static void main(String[] a) throws Exception {
        FreeShellPaneController c = new FreeShellPaneController();
        Method cf = FreeShellPaneController.class.getDeclaredMethod("csharpFinish",
                String.class, int.class, boolean.class, boolean.class, String.class);
        cf.setAccessible(true);
        String key = a[1];
        int mode = Integer.parseInt(a[2]);
        String tpl = new String(Files.readAllBytes(Paths.get(a[0])), "UTF-8");
        String out = (String) cf.invoke(c, tpl, mode, true, true, key);
        String dst = a[0].replace(".ashx", "_gen.ashx").replace(".aspx", "_gen.aspx");
        if (dst.equals(a[0])) dst = a[0] + ".gen";
        Files.write(Paths.get(dst), out.getBytes("UTF-8"));
        System.out.println("written " + dst + " len=" + out.length());
    }
}
