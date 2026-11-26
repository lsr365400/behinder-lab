import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Method;
import java.nio.file.*;

public class GenSmoke {
    public static void main(String[] a) throws Exception {
        FreeShellPaneController c = new FreeShellPaneController();
        Method m = FreeShellPaneController.class.getDeclaredMethod("genPhp", String.class, boolean.class, boolean.class, boolean.class);
        m.setAccessible(true);
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_v5_rand.php"),
            ((String)m.invoke(c, "rebeyond", true, true, true)).getBytes("UTF-8"));
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_v4_rand.php"),
            ((String)m.invoke(c, "rebeyond", false, true, false)).getBytes("UTF-8"));
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_v5_fixed.php"),
            ((String)m.invoke(c, "rebeyond", true, false, false)).getBytes("UTF-8"));
        System.out.println("GEN-OK 3 variants");
    }
}
