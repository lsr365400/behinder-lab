/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaField;
import com.sun.tools.hat.internal.model.Snapshot;

public abstract class JavaThing {
    protected JavaThing() {
    }

    public JavaThing dereference(Snapshot snapshot, JavaField javaField) {
        return this;
    }

    public boolean isSameTypeAs(JavaThing javaThing) {
        return this.getClass() == javaThing.getClass();
    }

    public abstract boolean isHeapAllocated();

    public abstract int getSize();

    public abstract String toString();

    public int compareTo(JavaThing javaThing) {
        return this.toString().compareTo(javaThing.toString());
    }
}

