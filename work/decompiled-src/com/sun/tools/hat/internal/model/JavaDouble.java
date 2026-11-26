/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaDouble
extends JavaValue {
    double value;

    public JavaDouble(double d) {
        this.value = d;
    }

    @Override
    public String toString() {
        return Double.toString(this.value);
    }
}

