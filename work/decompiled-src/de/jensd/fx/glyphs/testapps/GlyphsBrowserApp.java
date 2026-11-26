/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.testapps;

import de.jensd.fx.glyphs.testapps.GlyphsBrowser;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GlyphsBrowserApp
extends Application {
    @Override
    public void start(Stage primaryStage) {
        GlyphsBrowser iconsBrowser = new GlyphsBrowser();
        Scene scene = new Scene(iconsBrowser, 800.0, 600.0);
        scene.getStylesheets().add("/styles/iconsbrowser.css");
        primaryStage.setTitle("FontAwesomeFX Icons-Overview");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args2) {
        GlyphsBrowserApp.launch(args2);
    }
}

