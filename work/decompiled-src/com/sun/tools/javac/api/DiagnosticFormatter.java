/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import java.util.Locale;
import java.util.Set;
import javax.tools.Diagnostic;

public interface DiagnosticFormatter<D extends Diagnostic<?>> {
    public boolean displaySource(D var1);

    public String format(D var1, Locale var2);

    public String formatMessage(D var1, Locale var2);

    public String formatKind(D var1, Locale var2);

    public String formatSource(D var1, boolean var2, Locale var3);

    public String formatPosition(D var1, PositionKind var2, Locale var3);

    public Configuration getConfiguration();

    public static interface Configuration {
        public void setVisible(Set<DiagnosticPart> var1);

        public Set<DiagnosticPart> getVisible();

        public void setMultilineLimit(MultilineLimit var1, int var2);

        public int getMultilineLimit(MultilineLimit var1);

        public static enum DiagnosticPart {
            SUMMARY,
            DETAILS,
            SOURCE,
            SUBDIAGNOSTICS,
            JLS;

        }

        public static enum MultilineLimit {
            DEPTH,
            LENGTH;

        }
    }

    public static enum PositionKind {
        START,
        END,
        LINE,
        COLUMN,
        OFFSET;

    }
}

