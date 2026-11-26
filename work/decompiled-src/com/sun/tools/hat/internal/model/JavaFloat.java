/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaFloat
extends JavaValue {
    float value;

    public JavaFloat(float f) {
        this.value = f;
    }

    @Override
    public String toString() {
        return Float.toString(this.value);
    }
}

