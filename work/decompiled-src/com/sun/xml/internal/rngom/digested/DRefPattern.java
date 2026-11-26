/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;

public class DRefPattern
extends DPattern {
    private final DDefine target;

    public DRefPattern(DDefine target) {
        this.target = target;
    }

    @Override
    public boolean isNullable() {
        return this.target.isNullable();
    }

    public DDefine getTarget() {
        return this.target;
    }

    public String getName() {
        return this.target.getName();
    }

    public Object accept(DPatternVisitor visitor) {
        return visitor.onRef(this);
    }
}

