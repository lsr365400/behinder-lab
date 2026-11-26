/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.model.Multiplicity;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import java.math.BigInteger;

public final class MultiplicityCounter
implements XSTermFunction<Multiplicity> {
    public static final MultiplicityCounter theInstance = new MultiplicityCounter();

    private MultiplicityCounter() {
    }

    public Multiplicity particle(XSParticle p) {
        Multiplicity m = p.getTerm().apply(this);
        BigInteger max = m.max == null || BigInteger.valueOf(-1L).equals(p.getMaxOccurs()) ? null : p.getMaxOccurs();
        return Multiplicity.multiply(m, Multiplicity.create(p.getMinOccurs(), max));
    }

    @Override
    public Multiplicity wildcard(XSWildcard wc) {
        return Multiplicity.ONE;
    }

    @Override
    public Multiplicity modelGroupDecl(XSModelGroupDecl decl) {
        return this.modelGroup(decl.getModelGroup());
    }

    @Override
    public Multiplicity modelGroup(XSModelGroup group2) {
        boolean isChoice = group2.getCompositor() == XSModelGroup.CHOICE;
        Multiplicity r = Multiplicity.ZERO;
        for (XSParticle p : group2.getChildren()) {
            Multiplicity m = this.particle(p);
            r = r == null ? m : (isChoice ? Multiplicity.choice(r, m) : Multiplicity.group(r, m));
        }
        return r;
    }

    @Override
    public Multiplicity elementDecl(XSElementDecl decl) {
        return Multiplicity.ONE;
    }
}

