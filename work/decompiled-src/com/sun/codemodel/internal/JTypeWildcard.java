/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JTypeVar;
import java.util.Iterator;
import java.util.List;

final class JTypeWildcard
extends JClass {
    private final JClass bound;

    JTypeWildcard(JClass bound) {
        super(bound.owner());
        this.bound = bound;
    }

    @Override
    public String name() {
        return "? extends " + this.bound.name();
    }

    @Override
    public String fullName() {
        return "? extends " + this.bound.fullName();
    }

    @Override
    public JPackage _package() {
        return null;
    }

    @Override
    public JClass _extends() {
        if (this.bound != null) {
            return this.bound;
        }
        return this.owner().ref(Object.class);
    }

    @Override
    public Iterator<JClass> _implements() {
        return this.bound._implements();
    }

    @Override
    public boolean isInterface() {
        return false;
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    protected JClass substituteParams(JTypeVar[] variables, List<JClass> bindings) {
        JClass nb = this.bound.substituteParams(variables, bindings);
        if (nb == this.bound) {
            return this;
        }
        return new JTypeWildcard(nb);
    }

    @Override
    public void generate(JFormatter f) {
        if (this.bound._extends() == null) {
            f.p("?");
        } else {
            f.p("? extends").g(this.bound);
        }
    }
}

