/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DXmlTokenPattern;
import com.sun.xml.internal.rngom.nc.NameClass;

public class DAttributePattern
extends DXmlTokenPattern {
    public DAttributePattern(NameClass name) {
        super(name);
    }

    public Object accept(DPatternVisitor visitor) {
        return visitor.onAttribute(this);
    }
}

