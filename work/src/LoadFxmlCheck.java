import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;

/** FXML 离线加载校验：主类不继承 Application（绕过 JavaFX 运行时组件检查），内部类承载生命周期 */
public class LoadFxmlCheck {
    public static class Runner extends Application {
        @Override
        public void start(Stage stage) throws Exception {
            List<String> args = getParameters().getRaw();
            Parent p = (Parent)FXMLLoader.load(new File(args.get(0)).toURI().toURL());
            new Scene(p, 10, 10);
            System.out.println("FXML_OK " + args.get(0) + " children=" + p.getChildrenUnmodifiable().size());
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        Application.launch(Runner.class, args);
    }
}
