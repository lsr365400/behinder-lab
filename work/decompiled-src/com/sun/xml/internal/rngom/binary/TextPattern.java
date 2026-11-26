/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Alphabet;
import com.sun.xml.internal.rngom.binary.DuplicateAttributeDetector;
import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.RestrictionViolationException;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;

public class TextPattern
extends Pattern {
    TextPattern() {
        super(true, 2, 1);
    }

    @Override
    boolean samePattern(Pattern other) {
        return other instanceof TextPattern;
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitText();
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseText(this);
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 7: {
                throw new RestrictionViolationException("data_except_contains_text");
            }
            case 0: {
                throw new RestrictionViolationException("start_contains_text");
            }
            case 6: {
                throw new RestrictionViolationException("list_contains_text");
            }
        }
    }
}

