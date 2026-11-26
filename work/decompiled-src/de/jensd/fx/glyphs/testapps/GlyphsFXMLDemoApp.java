/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.testapps;

import de.jensd.fx.glyphs.testapps.GlyphsFXMLDemo;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GlyphsFXMLDemoApp
extends Application {
    @Override
    public void start(Stage primaryStage) {
        GlyphsFXMLDemo iconsFXMLDemo = new GlyphsFXMLDemo();
        Scene scene = new Scene(iconsFXMLDemo, 800.0, 600.0);
        scene.getStylesheets().add("/styles/glyphs.css");
        primaryStage.setTitle("FontAwesomeFX Icons-FXML-Demo");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args2) {
        GlyphsFXMLDemoApp.launch(args2);
    }
}

