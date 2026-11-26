/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JArrayClass;
import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JType;

public final class JPrimitiveType
extends JType {
    private final String typeName;
    private final JCodeModel owner;
    private final JClass wrapperClass;
    private JClass arrayClass;

    JPrimitiveType(JCodeModel owner, String typeName, Class<?> wrapper) {
        this.owner = owner;
        this.typeName = typeName;
        this.wrapperClass = owner.ref(wrapper);
    }

    @Override
    public JCodeModel owner() {
        return this.owner;
    }

    @Override
    public String fullName() {
        return this.typeName;
    }

    @Override
    public String name() {
        return this.fullName();
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }

    @Override
    public JClass array() {
        if (this.arrayClass == null) {
            this.arrayClass = new JArrayClass(this.owner, this);
        }
        return this.arrayClass;
    }

    @Override
    public JClass boxify() {
        return this.wrapperClass;
    }

    @Override
    public JType unboxify() {
        return this;
    }

    public JClass getWrapperClass() {
        return this.boxify();
    }

    public JExpression wrap(JExpression exp) {
        return JExpr._new(this.boxify()).arg(exp);
    }

    public JExpression unwrap(JExpression exp) {
        return exp.invoke(this.typeName + "Value");
    }

    @Override
    public void generate(JFormatter f) {
        f.p(this.typeName);
    }
}

