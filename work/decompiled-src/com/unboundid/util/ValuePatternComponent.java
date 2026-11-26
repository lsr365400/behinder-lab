/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import java.io.Serializable;

@NotExtensible
abstract class ValuePatternComponent
implements Serializable {
    private static final long serialVersionUID = -5740038096026337244L;

    ValuePatternComponent() {
    }

    abstract void append(@NotNull StringBuilder var1);

    abstract boolean supportsBackReference();
}

