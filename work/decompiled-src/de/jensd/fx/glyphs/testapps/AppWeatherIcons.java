/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.testapps;

import de.jensd.fx.glyphs.GlyphIcons;
import de.jensd.fx.glyphs.GlyphsDude;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcons;
import de.jensd.fx.glyphs.weathericons.WeatherIcon;
import de.jensd.fx.glyphs.weathericons.WeatherIcons;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AppWeatherIcons
extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        VBox root = new VBox();
        root.setSpacing(10.0);
        Text star = GlyphsDude.createIcon(FontAwesomeIcons.STAR, "4em");
        Text thermometer = GlyphsDude.createIcon(WeatherIcons.THERMOMETER, "4em");
        WeatherIcon umbrellaIcon = new WeatherIcon();
        root.getChildren().addAll((Node[])new Node[]{star, thermometer, umbrellaIcon});
        Scene scene = new Scene(root, 500.0, 800.0);
        primaryStage.setScene(scene);
        primaryStage.setTitle("FontAwesomeFX demo");
        primaryStage.show();
    }

    private MenuBar createMenubar() {
        MenuBar menuBar = new MenuBar();
        MenuItem openItem = new MenuItem("Open");
        GlyphsDude.setIcon(openItem, (GlyphIcons)FontAwesomeIcons.FILE);
        MenuItem saveItem = new MenuItem("Save");
        GlyphsDude.setIcon(saveItem, (GlyphIcons)FontAwesomeIcons.DOWNLOAD);
        MenuItem saveAsItem = new MenuItem("Save As...");
        GlyphsDude.setIcon(saveAsItem, (GlyphIcons)FontAwesomeIcons.DOWNLOAD);
        MenuItem exitItem = new MenuItem("Exit");
        GlyphsDude.setIcon(exitItem, (GlyphIcons)FontAwesomeIcons.SIGN_OUT);
        Menu menuFile = new Menu("File");
        menuFile.getItems().add(openItem);
        menuFile.getItems().add(saveItem);
        menuFile.getItems().add(saveAsItem);
        menuFile.getItems().add(new SeparatorMenuItem());
        menuFile.getItems().add(exitItem);
        Menu menuEdit = new Menu("Edit");
        Menu menuView = new Menu("View");
        menuBar.getMenus().addAll((Menu[])new Menu[]{menuFile, menuEdit, menuView});
        return menuBar;
    }

    public static void main(String[] args2) {
        System.setProperty("prism.lcdtext", "false");
        AppWeatherIcons.launch(args2);
    }
}

