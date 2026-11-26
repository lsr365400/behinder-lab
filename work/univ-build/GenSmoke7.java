import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Field;
import java.nio.file.*;

/** 全组合矩阵生成：执行器(3)×版本(自动时2)×响应(2)×变量名(2)×注释(2) = 24 个有效产物 */
public class GenSmoke7 {
    static Field f(String n) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(n);
        fl.setAccessible(true);
        return fl;
    }

    @SuppressWarnings("unchecked")
    static void gen(FreeShellPaneController c, int ver, int exec, int resp, int var, boolean junk, String out) throws Exception {
        ((ComboBox<String>) f("phpVerCmb").get(c)).getSelectionModel().select(ver);
        ((ComboBox<String>) f("phpExecCmb").get(c)).getSelectionModel().select(exec);
        ((ComboBox<String>) f("phpInvokerCmb").get(c)).getSelectionModel().select(resp);
        ((ComboBox<String>) f("phpKeyHiderCmb").get(c)).getSelectionModel().select(var);
        ((CheckBox) f("phpJunkChk").get(c)).setSelected(junk);
        c.genPhpShell();
        Files.write(Paths.get(out), ((TextArea) f("phpResultTxt").get(c)).getText().getBytes("UTF-8"));
    }

    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(GenSmoke7.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                System.out.println("FXML-LOAD-OK");
                FreeShellPaneController c = loader.getController();
                String dir = "D:/冰蝎二开/work/univ-build/gen-test/matrix/";
                new java.io.File(dir).mkdirs();
                int n = 0;
                for (int exec = 0; exec <= 2; exec++) {
                    int[] vers = exec == 0 ? new int[]{0, 1} : new int[]{0};
                    for (int ver : vers) {
                        for (int resp = 0; resp <= 1; resp++) {
                            for (int var = 0; var <= 1; var++) {
                                for (int j = 0; j <= 1; j++) {
                                    gen(c, ver, exec, resp, var, j == 1,
                                            dir + "m_e" + exec + "v" + ver + "_r" + resp + "_v" + var + "_j" + j + ".php");
                                    n++;
                                }
                            }
                        }
                    }
                }
                System.out.println("GENERATED=" + n);
            } catch (Throwable t) { err[0] = t; t.printStackTrace(System.out); }
        });
        Thread.sleep(10000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
