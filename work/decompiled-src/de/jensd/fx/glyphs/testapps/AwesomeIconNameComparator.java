/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.testapps;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcons;
import java.util.Comparator;

public class AwesomeIconNameComparator
implements Comparator<FontAwesomeIcons> {
    @Override
    public int compare(FontAwesomeIcons o1, FontAwesomeIcons o2) {
        if (o1 != null && o2 != null) {
            return o1.name().compareTo(o2.name());
        }
        return 0;
    }
}

