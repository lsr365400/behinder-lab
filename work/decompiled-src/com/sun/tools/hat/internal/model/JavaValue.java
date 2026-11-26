/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaThing;

public abstract class JavaValue
extends JavaThing {
    protected JavaValue() {
    }

    @Override
    public boolean isHeapAllocated() {
        return false;
    }

    @Override
    public abstract String toString();

    @Override
    public int getSize() {
        return 0;
    }
}

