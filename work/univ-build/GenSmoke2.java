import javafx.application.Platform;
import javafx.scene.control.*;

import net.rebeyond.behinder.ui.controller.FreeShellPaneController;
import java.lang.reflect.Field;
import java.nio.file.*;

public class GenSmoke2 {
    static void set(Object o, String f, Object v) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(f);
        fl.setAccessible(true);
        fl.set(o, v);
    }
    static String get(Object o, String f) throws Exception {
        Field fl = FreeShellPaneController.class.getDeclaredField(f);
        fl.setAccessible(true);
        return ((TextArea)fl.get(o)).getText();
    }
    static CheckBox mkChk(boolean sel) {
        CheckBox c = new CheckBox();
        c.setSelected(sel);
        return c;
    }
    public static void main(String[] a) throws Exception {
        javafx.application.Platform.startup(() -> {});
        FreeShellPaneController c = new FreeShellPaneController();
        ComboBox<String> jpl = new ComboBox<>();
        jpl.getItems().add("x"); jpl.getSelectionModel().select(0);
        set(c, "jspPayloadCmb", jpl);
        set(c, "jspPassTxt", new TextField("rebeyond"));
        set(c, "jspRandChk", mkChk(true));
        set(c, "jspResultTxt", new TextArea());
        set(c, "jspStatusLabel", new Label());
        c.genJspShell();
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_jsp_rand.jsp"), get(c, "jspResultTxt").getBytes("UTF-8"));

        set(c, "aspxPassTxt", new TextField("rebeyond"));
        set(c, "aspxRandChk", mkChk(true));
        set(c, "aspxResultTxt", new TextArea());
        set(c, "aspxStatusLabel", new Label());
        c.genAspxShell();
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_aspx_rand.ashx"), get(c, "aspxResultTxt").getBytes("UTF-8"));

        set(c, "ashxPassTxt", new TextField("rebeyond"));
        set(c, "ashxRandChk", mkChk(true));
        set(c, "ashxResultTxt", new TextArea());
        set(c, "ashxStatusLabel", new Label());
        c.genAshxShell();
        Files.write(Paths.get("D:/冰蝎二开/work/univ-build/gen-test/gen_ashx_rand.ashx"), get(c, "ashxResultTxt").getBytes("UTF-8"));
        System.out.println("GEN2-OK");
    }
}
