/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class HackJavaValue
extends JavaValue {
    private String value;
    private int size;

    public HackJavaValue(String string, int n) {
        this.value = string;
        this.size = n;
    }

    @Override
    public String toString() {
        return this.value;
    }

    @Override
    public int getSize() {
        return this.size;
    }
}

