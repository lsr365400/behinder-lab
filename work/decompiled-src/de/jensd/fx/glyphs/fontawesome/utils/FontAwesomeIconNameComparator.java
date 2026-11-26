/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package de.jensd.fx.glyphs.fontawesome.utils;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import java.util.Comparator;

public class FontAwesomeIconNameComparator
implements Comparator<FontAwesomeIcon> {
    @Override
    public int compare(FontAwesomeIcon o1, FontAwesomeIcon o2) {
        return o1 != null && o2 != null ? o1.name().compareTo(o2.name()) : 0;
    }
}

