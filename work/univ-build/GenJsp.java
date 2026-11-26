import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Field;
import java.nio.file.*;

/** JSP 三档生成冒烟：0 命令 / 1 Nashorn / 2 defineClass */
public class GenJsp {
    static Field f(String n) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(n);
        fl.setAccessible(true);
        return fl;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenJsp.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                loader.load();
                FreeShellPaneController c = loader.getController();
                ((TextField) f("jspPassTxt").get(c)).setText(a.length > 0 ? a[0] : "rebeyond");
                String d = "D:/冰蝎二开/work/univ-build/gen-test/jspmode/";
                new java.io.File(d).mkdirs();
                String[] names = {"jsp_cmd.jsp", "jsp_code_js.jsp", "jsp_code_cls.jsp"};
                for (int m = 0; m <= 2; m++) {
                    ((ComboBox<String>) f("jspModeCmb").get(c)).getSelectionModel().select(m);
                    c.genJspShell();
                    String code = ((TextArea) f("jspResultTxt").get(c)).getText();
                    Files.write(Paths.get(d + names[m]), code.getBytes("UTF-8"));
                    System.out.println("mode=" + m + " -> " + names[m] + " len=" + code.length());
                }
            } catch (Throwable t) { err[0] = t; t.printStackTrace(System.out); }
        });
        Thread.sleep(5000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
