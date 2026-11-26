/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAnnotatable;
import com.sun.codemodel.internal.JAnnotationUse;
import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JAssignmentTarget;
import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JDeclaration;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JJavaName;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.TypedAnnotationWriter;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class JVar
extends JExpressionImpl
implements JDeclaration,
JAssignmentTarget,
JAnnotatable {
    private JMods mods;
    private JType type;
    private String name;
    private JExpression init;
    private List<JAnnotationUse> annotations = null;

    JVar(JMods mods, JType type, String name, JExpression init) {
        this.mods = mods;
        this.type = type;
        this.name = name;
        this.init = init;
    }

    public JVar init(JExpression init) {
        this.init = init;
        return this;
    }

    public String name() {
        return this.name;
    }

    public void name(String name) {
        if (!JJavaName.isJavaIdentifier(name)) {
            throw new IllegalArgumentException();
        }
        this.name = name;
    }

    public JType type() {
        return this.type;
    }

    public JMods mods() {
        return this.mods;
    }

    public JType type(JType newType) {
        JType r = this.type;
        if (newType == null) {
            throw new IllegalArgumentException();
        }
        this.type = newType;
        return r;
    }

    @Override
    public JAnnotationUse annotate(JClass clazz) {
        if (this.annotations == null) {
            this.annotations = new ArrayList<JAnnotationUse>();
        }
        JAnnotationUse a = new JAnnotationUse(clazz);
        this.annotations.add(a);
        return a;
    }

    @Override
    public JAnnotationUse annotate(Class<? extends Annotation> clazz) {
        return this.annotate(this.type.owner().ref(clazz));
    }

    @Override
    public <W extends JAnnotationWriter> W annotate2(Class<W> clazz) {
        return TypedAnnotationWriter.create(clazz, this);
    }

    @Override
    public Collection<JAnnotationUse> annotations() {
        if (this.annotations == null) {
            this.annotations = new ArrayList<JAnnotationUse>();
        }
        return Collections.unmodifiableList(this.annotations);
    }

    protected boolean isAnnotated() {
        return this.annotations != null;
    }

    public void bind(JFormatter f) {
        if (this.annotations != null) {
            for (int i = 0; i < this.annotations.size(); ++i) {
                f.g(this.annotations.get(i)).nl();
            }
        }
        f.g(this.mods).g(this.type).id(this.name);
        if (this.init != null) {
            f.p('=').g(this.init);
        }
    }

    @Override
    public void declare(JFormatter f) {
        f.b(this).p(';').nl();
    }

    @Override
    public void generate(JFormatter f) {
        f.id(this.name);
    }

    @Override
    public JExpression assign(JExpression rhs) {
        return JExpr.assign(this, rhs);
    }

    @Override
    public JExpression assignPlus(JExpression rhs) {
        return JExpr.assignPlus(this, rhs);
    }
}

