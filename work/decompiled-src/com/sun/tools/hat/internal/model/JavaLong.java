/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaLong
extends JavaValue {
    long value;

    public JavaLong(long l) {
        this.value = l;
    }

    @Override
    public String toString() {
        return Long.toString(this.value);
    }
}

