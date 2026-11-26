import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Field;
import java.nio.file.*;

/** 四执行器冒烟：0 自动 / 1 create_function / 2 临时文件 / 3 eval */
public class GenSmoke8 {
    static Field f(String n) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(n);
        fl.setAccessible(true);
        return fl;
    }

    @SuppressWarnings("unchecked")
    static void gen(FreeShellPaneController c, int exec, String out) throws Exception {
        ((ComboBox<String>) f("phpExecCmb").get(c)).getSelectionModel().select(exec);
        c.genPhpShell();
        Files.write(Paths.get(out), ((TextArea) f("phpResultTxt").get(c)).getText().getBytes("UTF-8"));
        System.out.println("exec=" + exec + " -> " + out);
        System.out.println("  " + ((Label) f("phpStatusLabel").get(c)).getText());
    }

    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenSmoke8.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                System.out.println("FXML-LOAD-OK");
                FreeShellPaneController c = loader.getController();
                String d = "D:/冰蝎二开/work/univ-build/gen-test/exec/";
                new java.io.File(d).mkdirs();
                gen(c, 0, d + "ex_cf.php");
                gen(c, 1, d + "ex_tmp.php");
                gen(c, 2, d + "ex_eval.php");
            } catch (Throwable t) { err[0] = t; t.printStackTrace(System.out); }
        });
        Thread.sleep(6000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
