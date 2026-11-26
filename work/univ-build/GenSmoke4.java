import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.nio.file.*;

/** 新 PHP tab 冒烟：加载 FXML（验证 phpVerCmb 注入/所有 handler 绑定）→ 两版本各生成一份壳 */
public class GenSmoke4 {
    @SuppressWarnings("unchecked")
    static void gen(FreeShellPaneController c, int verIdx, String out) throws Exception {
        java.lang.reflect.Field fv = FreeShellPaneController.class.getDeclaredField("phpVerCmb");
        fv.setAccessible(true);
        ComboBox<String> ver = (ComboBox<String>) fv.get(c);
        ver.getSelectionModel().select(verIdx);
        c.genPhpShell();
        java.lang.reflect.Field ft = FreeShellPaneController.class.getDeclaredField("phpResultTxt");
        ft.setAccessible(true);
        TextArea ta = (TextArea) ft.get(c);
        java.lang.reflect.Field fs = FreeShellPaneController.class.getDeclaredField("phpStatusLabel");
        fs.setAccessible(true);
        Label st = (Label) fs.get(c);
        Files.write(Paths.get(out), ta.getText().getBytes("UTF-8"));
        System.out.println("verIdx=" + verIdx + " len=" + ta.getText().length());
        System.out.println("  status=" + st.getText());
    }

    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenSmoke4.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                System.out.println("FXML-LOAD-OK root=" + root.getClass().getSimpleName());
                FreeShellPaneController c = loader.getController();
                gen(c, 0, "D:/冰蝎二开/work/univ-build/gen-test/php8_gen.php");
                gen(c, 1, "D:/冰蝎二开/work/univ-build/gen-test/php7_gen.php");
            } catch (Throwable t) {
                err[0] = t;
                t.printStackTrace(System.out);
            }
        });
        Thread.sleep(5000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
