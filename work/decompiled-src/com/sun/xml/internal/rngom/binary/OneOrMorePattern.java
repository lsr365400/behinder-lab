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
import org.xml.sax.SAXException;

public class OneOrMorePattern
extends Pattern {
    Pattern p;

    OneOrMorePattern(Pattern p) {
        super(p.isNullable(), p.getContentType(), OneOrMorePattern.combineHashCode(19, p.hashCode()));
        this.p = p;
    }

    @Override
    Pattern expand(SchemaPatternBuilder b) {
        Pattern ep = this.p.expand(b);
        if (ep != this.p) {
            return b.makeOneOrMore(ep);
        }
        return this;
    }

    @Override
    void checkRecursion(int depth) throws SAXException {
        this.p.checkRecursion(depth);
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 0: {
                throw new RestrictionViolationException("start_contains_one_or_more");
            }
            case 7: {
                throw new RestrictionViolationException("data_except_contains_one_or_more");
            }
        }
        this.p.checkRestrictions(context == 1 ? 2 : context, dad, alpha);
        if (context != 6 && !OneOrMorePattern.contentTypeGroupable(this.p.getContentType(), this.p.getContentType())) {
            throw new RestrictionViolationException("one_or_more_string");
        }
    }

    @Override
    boolean samePattern(Pattern other) {
        return other instanceof OneOrMorePattern && this.p == ((OneOrMorePattern)other).p;
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitOneOrMore(this.p);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseOneOrMore(this);
    }

    Pattern getOperand() {
        return this.p;
    }
}

