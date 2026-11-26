/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

public class NameClassWalker
implements NameClassVisitor<Void> {
    @Override
    public Void visitChoice(NameClass nc1, NameClass nc2) {
        nc1.accept(this);
        return nc2.accept(this);
    }

    @Override
    public Void visitNsName(String ns) {
        return null;
    }

    @Override
    public Void visitNsNameExcept(String ns, NameClass nc) {
        return nc.accept(this);
    }

    @Override
    public Void visitAnyName() {
        return null;
    }

    @Override
    public Void visitAnyNameExcept(NameClass nc) {
        return nc.accept(this);
    }

    @Override
    public Void visitName(QName name) {
        return null;
    }

    @Override
    public Void visitNull() {
        return null;
    }
}

