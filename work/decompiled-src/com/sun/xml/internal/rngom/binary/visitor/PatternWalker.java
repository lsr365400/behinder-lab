/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary.visitor;

import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.visitor.PatternVisitor;
import com.sun.xml.internal.rngom.nc.NameClass;
import org.relaxng.datatype.Datatype;

public class PatternWalker
implements PatternVisitor {
    @Override
    public void visitEmpty() {
    }

    @Override
    public void visitNotAllowed() {
    }

    @Override
    public void visitError() {
    }

    @Override
    public void visitGroup(Pattern p1, Pattern p2) {
        this.visitBinary(p1, p2);
    }

    protected void visitBinary(Pattern p1, Pattern p2) {
        p1.accept(this);
        p2.accept(this);
    }

    @Override
    public void visitInterleave(Pattern p1, Pattern p2) {
        this.visitBinary(p1, p2);
    }

    @Override
    public void visitChoice(Pattern p1, Pattern p2) {
        this.visitBinary(p1, p2);
    }

    @Override
    public void visitOneOrMore(Pattern p) {
        p.accept(this);
    }

    @Override
    public void visitElement(NameClass nc, Pattern content) {
        content.accept(this);
    }

    @Override
    public void visitAttribute(NameClass ns, Pattern value) {
        value.accept(this);
    }

    @Override
    public void visitData(Datatype dt) {
    }

    @Override
    public void visitDataExcept(Datatype dt, Pattern except) {
    }

    @Override
    public void visitValue(Datatype dt, Object obj) {
    }

    @Override
    public void visitText() {
    }

    @Override
    public void visitList(Pattern p) {
        p.accept(this);
    }

    @Override
    public void visitAfter(Pattern p1, Pattern p2) {
    }
}

