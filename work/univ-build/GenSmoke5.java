import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.nio.file.*;

/** 明文响应退化路径：phpVer=0/1 + 响应加密=明文（index 1） */
public class GenSmoke5 {
    @SuppressWarnings("unchecked")
    static void gen(FreeShellPaneController c, int verIdx, String out) throws Exception {
        java.lang.reflect.Field fv = FreeShellPaneController.class.getDeclaredField("phpVerCmb");
        fv.setAccessible(true);
        ((ComboBox<String>) fv.get(c)).getSelectionModel().select(verIdx);
        java.lang.reflect.Field fi = FreeShellPaneController.class.getDeclaredField("phpInvokerCmb");
        fi.setAccessible(true);
        ((ComboBox<String>) fi.get(c)).getSelectionModel().select(1); // 明文响应
        c.genPhpShell();
        java.lang.reflect.Field ft = FreeShellPaneController.class.getDeclaredField("phpResultTxt");
        ft.setAccessible(true);
        Files.write(Paths.get(out), ((TextArea) ft.get(c)).getText().getBytes("UTF-8"));
        java.lang.reflect.Field fs = FreeShellPaneController.class.getDeclaredField("phpStatusLabel");
        fs.setAccessible(true);
        System.out.println("verIdx=" + verIdx + " status=" + ((Label) fs.get(c)).getText());
    }

    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenSmoke5.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                FreeShellPaneController c = loader.getController();
                gen(c, 0, "D:/冰蝎二开/work/univ-build/gen-test/plain8.php");
                gen(c, 1, "D:/冰蝎二开/work/univ-build/gen-test/plain7.php");
            } catch (Throwable t) { err[0] = t; t.printStackTrace(System.out); }
        });
        Thread.sleep(5000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
