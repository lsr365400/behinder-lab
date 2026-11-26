/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;

public class ErrorPattern
extends Pattern {
    ErrorPattern() {
        super(false, 0, 3);
    }

    @Override
    boolean samePattern(Pattern other) {
        return other instanceof ErrorPattern;
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitError();
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseError(this);
    }
}

