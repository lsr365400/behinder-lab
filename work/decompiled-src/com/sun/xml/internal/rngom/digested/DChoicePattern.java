/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DContainerPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;

public class DChoicePattern
extends DContainerPattern {
    @Override
    public boolean isNullable() {
        DPattern p = this.firstChild();
        while (p != null) {
            if (p.isNullable()) {
                return true;
            }
            p = p.next;
        }
        return false;
    }

    @Override
    public <V> V accept(DPatternVisitor<V> visitor) {
        return visitor.onChoice(this);
    }
}

