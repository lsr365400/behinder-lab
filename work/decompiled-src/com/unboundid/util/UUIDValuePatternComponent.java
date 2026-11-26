/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.CryptoHelper;
import com.unboundid.util.NotNull;
import com.unboundid.util.ValuePatternComponent;

final class UUIDValuePatternComponent
extends ValuePatternComponent {
    private static final long serialVersionUID = -5006381863724555309L;

    UUIDValuePatternComponent() {
    }

    @Override
    void append(@NotNull StringBuilder buffer) {
        buffer.append(CryptoHelper.getRandomUUID());
    }

    @Override
    boolean supportsBackReference() {
        return true;
    }
}

