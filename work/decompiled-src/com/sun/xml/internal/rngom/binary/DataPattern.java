/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Alphabet;
import com.sun.xml.internal.rngom.binary.DuplicateAttributeDetector;
import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.RestrictionViolationException;
import com.sun.xml.internal.rngom.binary.StringPattern;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;
import org.relaxng.datatype.Datatype;

public class DataPattern
extends StringPattern {
    private Datatype dt;

    DataPattern(Datatype dt) {
        super(DataPattern.combineHashCode(31, dt.hashCode()));
        this.dt = dt;
    }

    @Override
    boolean samePattern(Pattern other) {
        if (other.getClass() != this.getClass()) {
            return false;
        }
        return this.dt.equals(((DataPattern)other).dt);
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitData(this.dt);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseData(this);
    }

    Datatype getDatatype() {
        return this.dt;
    }

    boolean allowsAnyString() {
        return false;
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 0: {
                throw new RestrictionViolationException("start_contains_data");
            }
        }
    }
}

