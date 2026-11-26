/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaChar
extends JavaValue {
    char value;

    public JavaChar(char c) {
        this.value = c;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }
}

