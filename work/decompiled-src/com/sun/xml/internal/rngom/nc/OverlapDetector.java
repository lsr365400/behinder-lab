/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import com.sun.xml.internal.rngom.nc.SimpleNameClass;
import javax.xml.namespace.QName;

class OverlapDetector
implements NameClassVisitor<Void> {
    private NameClass nc1;
    private NameClass nc2;
    private boolean overlaps = false;
    static final String IMPOSSIBLE = "\u0000";

    private OverlapDetector(NameClass nc1, NameClass nc2) {
        this.nc1 = nc1;
        this.nc2 = nc2;
        nc1.accept(this);
        nc2.accept(this);
    }

    private void probe(QName name) {
        if (this.nc1.contains(name) && this.nc2.contains(name)) {
            this.overlaps = true;
        }
    }

    @Override
    public Void visitChoice(NameClass nc1, NameClass nc2) {
        nc1.accept(this);
        nc2.accept(this);
        return null;
    }

    @Override
    public Void visitNsName(String ns) {
        this.probe(new QName(ns, IMPOSSIBLE));
        return null;
    }

    @Override
    public Void visitNsNameExcept(String ns, NameClass ex) {
        this.probe(new QName(ns, IMPOSSIBLE));
        ex.accept(this);
        return null;
    }

    @Override
    public Void visitAnyName() {
        this.probe(new QName(IMPOSSIBLE, IMPOSSIBLE));
        return null;
    }

    @Override
    public Void visitAnyNameExcept(NameClass ex) {
        this.probe(new QName(IMPOSSIBLE, IMPOSSIBLE));
        ex.accept(this);
        return null;
    }

    @Override
    public Void visitName(QName name) {
        this.probe(name);
        return null;
    }

    @Override
    public Void visitNull() {
        return null;
    }

    static boolean overlap(NameClass nc1, NameClass nc2) {
        if (nc2 instanceof SimpleNameClass) {
            SimpleNameClass snc = (SimpleNameClass)nc2;
            return nc1.contains(snc.name);
        }
        if (nc1 instanceof SimpleNameClass) {
            SimpleNameClass snc = (SimpleNameClass)nc1;
            return nc2.contains(snc.name);
        }
        return new OverlapDetector((NameClass)nc1, (NameClass)nc2).overlaps;
    }
}

