/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaShort
extends JavaValue {
    short value;

    public JavaShort(short s) {
        this.value = s;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }
}

