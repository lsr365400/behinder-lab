/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDeclaration;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JGenerifiable;
import com.sun.codemodel.internal.JTypeVar;
import java.util.ArrayList;
import java.util.List;

abstract class JGenerifiableImpl
implements JGenerifiable,
JDeclaration {
    private List<JTypeVar> typeVariables = null;

    JGenerifiableImpl() {
    }

    protected abstract JCodeModel owner();

    @Override
    public void declare(JFormatter f) {
        if (this.typeVariables != null) {
            f.p('<');
            for (int i = 0; i < this.typeVariables.size(); ++i) {
                if (i != 0) {
                    f.p(',');
                }
                f.d(this.typeVariables.get(i));
            }
            f.p('>');
        }
    }

    @Override
    public JTypeVar generify(String name) {
        JTypeVar v = new JTypeVar(this.owner(), name);
        if (this.typeVariables == null) {
            this.typeVariables = new ArrayList<JTypeVar>(3);
        }
        this.typeVariables.add(v);
        return v;
    }

    @Override
    public JTypeVar generify(String name, Class<?> bound) {
        return this.generify(name, this.owner().ref(bound));
    }

    @Override
    public JTypeVar generify(String name, JClass bound) {
        return this.generify(name).bound(bound);
    }

    @Override
    public JTypeVar[] typeParams() {
        if (this.typeVariables == null) {
            return JTypeVar.EMPTY_ARRAY;
        }
        return this.typeVariables.toArray(new JTypeVar[this.typeVariables.size()]);
    }
}

