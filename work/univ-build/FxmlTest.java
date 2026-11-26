import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class FxmlTest {
    public static void main(String[] a) throws Exception {
        Platform.startup(() -> {});
        final Throwable[] err = {null};
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(FxmlTest.class.getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
                Parent root = loader.load();
                System.out.println("FXML-LOAD-OK root=" + root);
            } catch (Throwable t) {
                err[0] = t;
                t.printStackTrace(System.out);
            }
        });
        Thread.sleep(3000);
        System.out.println("DONE err=" + (err[0] != null));
        Platform.exit();
    }
}
