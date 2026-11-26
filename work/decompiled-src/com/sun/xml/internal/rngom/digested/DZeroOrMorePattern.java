/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DUnaryPattern;

public class DZeroOrMorePattern
extends DUnaryPattern {
    @Override
    public boolean isNullable() {
        return true;
    }

    public Object accept(DPatternVisitor visitor) {
        return visitor.onZeroOrMore(this);
    }
}

