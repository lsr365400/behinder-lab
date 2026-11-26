/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Alphabet;
import com.sun.xml.internal.rngom.binary.DuplicateAttributeDetector;
import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.RestrictionViolationException;
import com.sun.xml.internal.rngom.binary.SchemaPatternBuilder;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public class ListPattern
extends Pattern {
    Pattern p;
    Locator locator;

    ListPattern(Pattern p, Locator locator) {
        super(false, 3, ListPattern.combineHashCode(37, p.hashCode()));
        this.p = p;
        this.locator = locator;
    }

    @Override
    Pattern expand(SchemaPatternBuilder b) {
        Pattern ep = this.p.expand(b);
        if (ep != this.p) {
            return b.makeList(ep, this.locator);
        }
        return this;
    }

    @Override
    void checkRecursion(int depth) throws SAXException {
        this.p.checkRecursion(depth);
    }

    @Override
    boolean samePattern(Pattern other) {
        return other instanceof ListPattern && this.p == ((ListPattern)other).p;
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitList(this.p);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseList(this);
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 7: {
                throw new RestrictionViolationException("data_except_contains_list");
            }
            case 0: {
                throw new RestrictionViolationException("start_contains_list");
            }
            case 6: {
                throw new RestrictionViolationException("list_contains_list");
            }
        }
        try {
            this.p.checkRestrictions(6, dad, null);
        } catch (RestrictionViolationException e) {
            e.maybeSetLocator(this.locator);
            throw e;
        }
    }

    Pattern getOperand() {
        return this.p;
    }
}

