/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.weathericons;

import de.jensd.fx.glyphs.GlyphIcon;
import de.jensd.fx.glyphs.weathericons.WeatherIcons;
import javafx.scene.text.Font;

public class WeatherIcon
extends GlyphIcon<WeatherIcons> {
    public static final String TTF_PATH = "/de/jensd/fx/glyphs/weathericons/weathericons-regular-webfont.ttf";
    public static final String FONT_FAMILY = "'weather icons'";

    @Override
    public WeatherIcons getDefaultGlyph() {
        return WeatherIcons.ALIEN;
    }

    static {
        Font.loadFont(WeatherIcon.class.getResource(TTF_PATH).toExternalForm(), 10.0);
    }
}

