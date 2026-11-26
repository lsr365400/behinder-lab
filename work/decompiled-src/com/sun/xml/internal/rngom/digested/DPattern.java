/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.digested.DAnnotation;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.PatternParseable;
import com.sun.xml.internal.rngom.parse.Parseable;
import org.xml.sax.Locator;

public abstract class DPattern
implements ParsedPattern {
    Locator location;
    DAnnotation annotation;
    DPattern next;
    DPattern prev;

    public Locator getLocation() {
        return this.location;
    }

    public DAnnotation getAnnotation() {
        if (this.annotation == null) {
            return DAnnotation.EMPTY;
        }
        return this.annotation;
    }

    public abstract boolean isNullable();

    public abstract <V> V accept(DPatternVisitor<V> var1);

    public Parseable createParseable() {
        return new PatternParseable(this);
    }

    public final boolean isElement() {
        return this instanceof DElementPattern;
    }

    public final boolean isAttribute() {
        return this instanceof DAttributePattern;
    }
}

