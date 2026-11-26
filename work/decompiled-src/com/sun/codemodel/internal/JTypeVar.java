/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDeclaration;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JPackage;
import java.util.Iterator;
import java.util.List;

public final class JTypeVar
extends JClass
implements JDeclaration {
    private final String name;
    private JClass bound;

    JTypeVar(JCodeModel owner, String _name) {
        super(owner);
        this.name = _name;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public String fullName() {
        return this.name;
    }

    @Override
    public JPackage _package() {
        return null;
    }

    public JTypeVar bound(JClass c) {
        if (this.bound != null) {
            throw new IllegalArgumentException("type variable has an existing class bound " + this.bound);
        }
        this.bound = c;
        return this;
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
    public void declare(JFormatter f) {
        f.id(this.name);
        if (this.bound != null) {
            f.p("extends").g(this.bound);
        }
    }

    @Override
    protected JClass substituteParams(JTypeVar[] variables, List<JClass> bindings) {
        for (int i = 0; i < variables.length; ++i) {
            if (variables[i] != this) continue;
            return bindings.get(i);
        }
        return this;
    }

    @Override
    public void generate(JFormatter f) {
        f.id(this.name);
    }
}

