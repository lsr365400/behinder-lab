/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;

public class DNotAllowedPattern
extends DPattern {
    @Override
    public boolean isNullable() {
        return false;
    }

    public Object accept(DPatternVisitor visitor) {
        return visitor.onNotAllowed(this);
    }
}

