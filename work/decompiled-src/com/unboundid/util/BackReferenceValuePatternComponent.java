/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotNull;
import com.unboundid.util.ValuePatternComponent;

final class BackReferenceValuePatternComponent
extends ValuePatternComponent {
    private static final long serialVersionUID = 417294789313497595L;
    private final int index;

    BackReferenceValuePatternComponent(int index) {
        this.index = index;
    }

    int getIndex() {
        return this.index;
    }

    @Override
    void append(@NotNull StringBuilder buffer) {
        throw new AssertionError((Object)"Unexpected call to BackReferenceValuePatternComponent.append");
    }

    @Override
    boolean supportsBackReference() {
        return true;
    }
}

