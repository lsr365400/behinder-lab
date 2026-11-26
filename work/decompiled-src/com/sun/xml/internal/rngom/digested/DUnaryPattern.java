/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DPattern;

public abstract class DUnaryPattern
extends DPattern {
    private DPattern child;

    public DPattern getChild() {
        return this.child;
    }

    public void setChild(DPattern child) {
        this.child = child;
    }
}

