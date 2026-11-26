import javafx.application.Platform;
import javafx.scene.control.*;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Field;
import java.nio.file.*;

public class GenSmoke3 {
    static void set(Object o, String f, Object v) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(f);
        fl.setAccessible(true);
        fl.set(o, v);
    }
    static String get(Object o, String f) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(f);
        fl.setAccessible(true);
        return ((TextArea) fl.get(o)).getText();
    }
    static CheckBox mkChk(boolean sel) {
        CheckBox c = new CheckBox();
        c.setSelected(sel);
        return c;
    }
    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        FreeShellPaneController c = new FreeShellPaneController();
        set(c, "phpAddUserTxt", new TextField("t_payload"));
        set(c, "phpAddPassTxt", new TextField("P@ss123!"));
        set(c, "phpResultTxt", new TextArea());
        set(c, "phpStatusLabel", new Label());
        c.genAddUserPhp();
        String out = get(c, "phpResultTxt");
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_adduser.php"), out.getBytes("UTF-8"));
        System.out.println("LEN=" + out.length());
        System.out.println(out.substring(0, Math.min(300, out.length())));
    }
}
