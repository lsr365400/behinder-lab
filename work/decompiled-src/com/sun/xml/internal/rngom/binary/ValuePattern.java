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

public class ValuePattern
extends StringPattern {
    Object obj;
    Datatype dt;

    ValuePattern(Datatype dt, Object obj) {
        super(ValuePattern.combineHashCode(27, obj.hashCode()));
        this.dt = dt;
        this.obj = obj;
    }

    @Override
    boolean samePattern(Pattern other) {
        if (this.getClass() != other.getClass()) {
            return false;
        }
        if (!(other instanceof ValuePattern)) {
            return false;
        }
        return this.dt.equals(((ValuePattern)other).dt) && this.dt.sameValue(this.obj, ((ValuePattern)other).obj);
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitValue(this.dt, this.obj);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseValue(this);
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 0: {
                throw new RestrictionViolationException("start_contains_value");
            }
        }
    }

    Datatype getDatatype() {
        return this.dt;
    }

    Object getValue() {
        return this.obj;
    }
}

