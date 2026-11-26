/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaBoolean
extends JavaValue {
    boolean value;

    public JavaBoolean(boolean bl) {
        this.value = bl;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }
}

