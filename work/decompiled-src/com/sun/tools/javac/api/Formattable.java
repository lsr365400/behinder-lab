/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import com.sun.tools.javac.api.Messages;
import java.util.Locale;

public interface Formattable {
    public String toString(Locale var1, Messages var2);

    public String getKind();

    public static class LocalizedString
    implements Formattable {
        String key;

        public LocalizedString(String string) {
            this.key = string;
        }

        @Override
        public String toString(Locale locale, Messages messages) {
            return messages.getLocalizedString(locale, this.key, new Object[0]);
        }

        @Override
        public String getKind() {
            return "LocalizedString";
        }

        public String toString() {
            return this.key;
        }
    }
}

