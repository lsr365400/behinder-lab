/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.testapps;

import de.jensd.fx.glyphs.weathericons.WeatherIcons;
import java.util.Comparator;

public class WeatherIconNameComparator
implements Comparator<WeatherIcons> {
    @Override
    public int compare(WeatherIcons o1, WeatherIcons o2) {
        if (o1 != null && o2 != null) {
            return o1.name().compareTo(o2.name());
        }
        return 0;
    }
}

