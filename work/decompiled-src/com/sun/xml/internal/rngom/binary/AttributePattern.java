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
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.SimpleNameClass;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public final class AttributePattern
extends Pattern {
    private NameClass nameClass;
    private Pattern p;
    private Locator loc;

    AttributePattern(NameClass nameClass, Pattern value, Locator loc) {
        super(false, 0, AttributePattern.combineHashCode(29, nameClass.hashCode(), value.hashCode()));
        this.nameClass = nameClass;
        this.p = value;
        this.loc = loc;
    }

    @Override
    Pattern expand(SchemaPatternBuilder b) {
        Pattern ep = this.p.expand(b);
        if (ep != this.p) {
            return b.makeAttribute(this.nameClass, ep, this.loc);
        }
        return this;
    }

    @Override
    void checkRestrictions(int context, DuplicateAttributeDetector dad, Alphabet alpha) throws RestrictionViolationException {
        switch (context) {
            case 0: {
                throw new RestrictionViolationException("start_contains_attribute");
            }
            case 1: {
                if (!this.nameClass.isOpen()) break;
                throw new RestrictionViolationException("open_name_class_not_repeated");
            }
            case 3: {
                throw new RestrictionViolationException("one_or_more_contains_group_contains_attribute");
            }
            case 4: {
                throw new RestrictionViolationException("one_or_more_contains_interleave_contains_attribute");
            }
            case 6: {
                throw new RestrictionViolationException("list_contains_attribute");
            }
            case 5: {
                throw new RestrictionViolationException("attribute_contains_attribute");
            }
            case 7: {
                throw new RestrictionViolationException("data_except_contains_attribute");
            }
        }
        if (!dad.addAttribute(this.nameClass)) {
            if (this.nameClass instanceof SimpleNameClass) {
                throw new RestrictionViolationException("duplicate_attribute_detail", ((SimpleNameClass)this.nameClass).name);
            }
            throw new RestrictionViolationException("duplicate_attribute");
        }
        try {
            this.p.checkRestrictions(5, null, null);
        } catch (RestrictionViolationException e) {
            e.maybeSetLocator(this.loc);
            throw e;
        }
    }

    @Override
    boolean samePattern(Pattern other) {
        if (!(other instanceof AttributePattern)) {
            return false;
        }
        AttributePattern ap = (AttributePattern)other;
        return this.nameClass.equals(ap.nameClass) && this.p == ap.p;
    }

    @Override
    void checkRecursion(int depth) throws SAXException {
        this.p.checkRecursion(depth);
    }

    @Override
    public void accept(PatternVisitor visitor) {
        visitor.visitAttribute(this.nameClass, this.p);
    }

    @Override
    public Object apply(PatternFunction f) {
        return f.caseAttribute(this);
    }

    public Pattern getContent() {
        return this.p;
    }

    public NameClass getNameClass() {
        return this.nameClass;
    }

    public Locator getLocator() {
        return this.loc;
    }
}

