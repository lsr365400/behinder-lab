/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.css.converter;

import javafx.css.ParsedValue;
import javafx.css.StyleConverter;
import javafx.scene.text.Font;

public final class BooleanConverter
extends StyleConverter<String, Boolean> {
    public static StyleConverter<String, Boolean> getInstance() {
        return Holder.INSTANCE;
    }

    private BooleanConverter() {
    }

    @Override
    public Boolean convert(ParsedValue<String, Boolean> parsedValue, Font font) {
        String string = parsedValue.getValue();
        return Boolean.valueOf(string);
    }

    public String toString() {
        return "BooleanConverter";
    }

    private static class Holder {
        static final BooleanConverter INSTANCE = new BooleanConverter();

        private Holder() {
        }
    }
}

