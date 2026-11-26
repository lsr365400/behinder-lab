import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.nio.file.*;

/** 三执行器冒烟：auto(7/8) + eval + assert，全部从 jar 内取 class/模板 */
public class GenSmoke6 {
    @SuppressWarnings("unchecked")
    static void gen(FreeShellPaneController c, int verIdx, int execIdx, String out) throws Exception {
        java.lang.reflect.Field fv = FreeShellPaneController.class.getDeclaredField("phpVerCmb");
        fv.setAccessible(true);
        ((ComboBox<String>) fv.get(c)).getSelectionModel().select(verIdx);
        java.lang.reflect.Field fe = FreeShellPaneController.class.getDeclaredField("phpExecCmb");
        fe.setAccessible(true);
        ((ComboBox<String>) fe.get(c)).getSelectionModel().select(execIdx);
        c.genPhpShell();
        java.lang.reflect.Field ft = FreeShellPaneController.class.getDeclaredField("phpResultTxt");
        ft.setAccessible(true);
        Files.write(Paths.get(out), ((TextArea) ft.get(c)).getText().getBytes("UTF-8"));
        java.lang.reflect.Field fs = FreeShellPaneController.class.getDeclaredField("phpStatusLabel");
        fs.setAccessible(true);
        System.out.println("ver=" + verIdx + " exec=" + execIdx + " -> " + out);
        System.out.println("  " + ((Label) fs.get(c)).getText());
    }

    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenSmoke6.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                System.out.println("FXML-LOAD-OK " + root.getClass().getSimpleName());
                FreeShellPaneController c = loader.getController();
                gen(c, 0, 0, "D:/冰蝎二开/work/univ-build/gen-test/auto8.php");
                gen(c, 1, 0, "D:/冰蝎二开/work/univ-build/gen-test/auto7.php");
                gen(c, 0, 1, "D:/冰蝎二开/work/univ-build/gen-test/tmpforce.php");
                gen(c, 0, 2, "D:/冰蝎二开/work/univ-build/gen-test/eval8.php");
            } catch (Throwable t) { err[0] = t; t.printStackTrace(System.out); }
        });
        Thread.sleep(5000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
