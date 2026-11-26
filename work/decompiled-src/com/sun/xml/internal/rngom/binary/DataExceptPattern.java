/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary;

import com.sun.xml.internal.rngom.binary.Alphabet;
import com.sun.xml.internal.rngom.binary.DataPattern;
import com.sun.xml.internal.rngom.binary.DuplicateAttributeDetector;
import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.RestrictionViolationException;
import com.sun.xml.internal.rngom.binary.visitor.PatternFunction;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;
import org.relaxng.datatype.Datatype;
import org.xml.sax.Locator;

public class DataExceptPattern
extends DataPattern {
    private Pattern except;
    private Locator loc;

    DataExceptPattern(Datatype dt, Pattern except, Locator loc) {
        super(dt);
        this.except = except;
        this.loc = loc;
    }

    @Override
    boolean samePattern(Pattern other) {
        if (!super.samePattern(other)) {
            return false;
        }
        return this.except.samePattern(((DataExceptPattern)other).except);
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitDataExcept(this.getDatatype(), this.except);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseDataExcept(this);
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        super.checkRestrictions(context, dad, alpha);
        try {
            this.except.checkRestrictions(7, null, null);
        } catch (RestrictionViolationException e) {
            e.maybeSetLocator(this.loc);
            throw e;
        }
    }

    Pattern getExcept() {
        return this.except;
    }
}

