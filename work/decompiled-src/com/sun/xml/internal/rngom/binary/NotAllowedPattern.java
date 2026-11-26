/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;

public class NotAllowedPattern
extends Pattern {
    NotAllowedPattern() {
        super(false, 0, 7);
    }

    @Override
    boolean isNotAllowed() {
        return true;
    }

    @Override
    boolean samePattern(Pattern other) {
        return other.getClass() == this.getClass();
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitNotAllowed();
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseNotAllowed(this);
    }
}

