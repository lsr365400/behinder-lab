/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotNull;
import com.unboundid.util.ValuePatternComponent;

final class StringValuePatternComponent
extends ValuePatternComponent {
    private static final long serialVersionUID = -5948022796724341802L;
    @NotNull
    private final String valueString;

    StringValuePatternComponent(@NotNull String valueString) {
        this.valueString = valueString;
    }

    @Override
    void append(@NotNull StringBuilder buffer) {
        buffer.append(this.valueString);
    }

    @Override
    boolean supportsBackReference() {
        return false;
    }
}

