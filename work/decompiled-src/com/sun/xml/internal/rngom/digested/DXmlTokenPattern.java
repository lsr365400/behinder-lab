/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DUnaryPattern;
import com.sun.xml.internal.rngom.nc.NameClass;

public abstract class DXmlTokenPattern
extends DUnaryPattern {
    private final NameClass name;

    public DXmlTokenPattern(NameClass name) {
        this.name = name;
    }

    public NameClass getName() {
        return this.name;
    }

    @Override
    public final boolean isNullable() {
        return false;
    }
}

