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

public final class JNullType
extends JClass {
    JNullType(JCodeModel _owner) {
        super(_owner);
    }

    @Override
    public String name() {
        return "null";
    }

    @Override
    public String fullName() {
        return "null";
    }

    @Override
    public JPackage _package() {
        return this.owner()._package("");
    }

    @Override
    public JClass _extends() {
        return null;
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

