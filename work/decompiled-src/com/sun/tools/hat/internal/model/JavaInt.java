/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaInt
extends JavaValue {
    int value;

    public JavaInt(int n) {
        this.value = n;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }
}

