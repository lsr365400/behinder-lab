/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JTypeVar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

final class JDirectClass
extends JClass {
    private final String fullName;

    public JDirectClass(JCodeModel _owner, String fullName) {
        super(_owner);
        this.fullName = fullName;
    }

    @Override
    public String name() {
        int i = this.fullName.lastIndexOf(46);
        if (i >= 0) {
            return this.fullName.substring(i + 1);
        }
        return this.fullName;
    }

    @Override
    public String fullName() {
        return this.fullName;
    }

    @Override
    public JPackage _package() {
        int i = this.fullName.lastIndexOf(46);
        if (i >= 0) {
            return this.owner()._package(this.fullName.substring(0, i));
        }
        return this.owner().rootPackage();
    }

    @Override
    public JClass _extends() {
        return this.owner().ref(Object.class);
    }

    @Override
    public Iterator<JClass> _implements() {
        return Collections.emptyList().iterator();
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
        return this;
    }
}

