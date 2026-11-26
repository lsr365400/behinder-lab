/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAnnotatable;
import com.sun.codemodel.internal.JAnnotationUse;
import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDeclaration;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JDocComment;
import com.sun.codemodel.internal.JDocCommentable;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JGenerifiableImpl;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;
import com.sun.codemodel.internal.TypedAnnotationWriter;
import com.sun.codemodel.internal.util.ClassNameComparator;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class JMethod
extends JGenerifiableImpl
implements JDeclaration,
JAnnotatable,
JDocCommentable {
    private JMods mods;
    private JType type = null;
    private String name = null;
    private final List<JVar> params = new ArrayList<JVar>();
    private Set<JClass> _throws;
    private JBlock body = null;
    private JDefinedClass outer;
    private JDocComment jdoc = null;
    private JVar varParam = null;
    private List<JAnnotationUse> annotations = null;
    private JExpression defaultValue = null;

    private boolean isConstructor() {
        return this.type == null;
    }

    JMethod(JDefinedClass outer, int mods, JType type, String name) {
        this.mods = JMods.forMethod(mods);
        this.type = type;
        this.name = name;
        this.outer = outer;
    }

    JMethod(int mods, JDefinedClass _class) {
        this.mods = JMods.forMethod(mods);
        this.type = null;
        this.name = _class.name();
        this.outer = _class;
    }

    private Set<JClass> getThrows() {
        if (this._throws == null) {
            this._throws = new TreeSet<JClass>(ClassNameComparator.theInstance);
        }
        return this._throws;
    }

    public JMethod _throws(JClass exception) {
        this.getThrows().add(exception);
        return this;
    }

    public JMethod _throws(Class<? extends Throwable> exception) {
        return this._throws(this.outer.owner().ref(exception));
    }

    public List<JVar> params() {
        return Collections.unmodifiableList(this.params);
    }

    public JVar param(int mods, JType type, String name) {
        JVar v = new JVar(JMods.forVar(mods), type, name, null);
        this.params.add(v);
        return v;
    }

    public JVar param(JType type, String name) {
        return this.param(0, type, name);
    }

    public JVar param(int mods, Class<?> type, String name) {
        return this.param(mods, this.outer.owner()._ref(type), name);
    }

    public JVar param(Class<?> type, String name) {
        return this.param(this.outer.owner()._ref(type), name);
    }

    public JVar varParam(Class<?> type, String name) {
        return this.varParam(this.outer.owner()._ref(type), name);
    }

    public JVar varParam(JType type, String name) {
        if (!this.hasVarArgs()) {
            this.varParam = new JVar(JMods.forVar(0), type.array(), name, null);
            return this.varParam;
        }
        throw new IllegalStateException("Cannot have two varargs in a method,\nCheck if varParam method of JMethod is invoked more than once");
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
        return this.annotate(this.owner().ref(clazz));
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

    public boolean hasVarArgs() {
        return this.varParam != null;
    }

    public String name() {
        return this.name;
    }

    public void name(String n) {
        this.name = n;
    }

    public JType type() {
        return this.type;
    }

    public void type(JType t2) {
        this.type = t2;
    }

    public JType[] listParamTypes() {
        JType[] r = new JType[this.params.size()];
        for (int i = 0; i < r.length; ++i) {
            r[i] = this.params.get(i).type();
        }
        return r;
    }

    public JType listVarParamType() {
        if (this.varParam != null) {
            return this.varParam.type();
        }
        return null;
    }

    public JVar[] listParams() {
        return this.params.toArray(new JVar[this.params.size()]);
    }

    public JVar listVarParam() {
        return this.varParam;
    }

    public boolean hasSignature(JType[] argTypes) {
        JVar[] p = this.listParams();
        if (p.length != argTypes.length) {
            return false;
        }
        for (int i = 0; i < p.length; ++i) {
            if (p[i].type().equals(argTypes[i])) continue;
            return false;
        }
        return true;
    }

    public JBlock body() {
        if (this.body == null) {
            this.body = new JBlock();
        }
        return this.body;
    }

    public void declareDefaultValue(JExpression value) {
        this.defaultValue = value;
    }

    @Override
    public JDocComment javadoc() {
        if (this.jdoc == null) {
            this.jdoc = new JDocComment(this.owner());
        }
        return this.jdoc;
    }

    @Override
    public void declare(JFormatter f) {
        if (this.jdoc != null) {
            f.g(this.jdoc);
        }
        if (this.annotations != null) {
            for (JAnnotationUse a : this.annotations) {
                f.g(a).nl();
            }
        }
        f.g(this.mods);
        super.declare(f);
        if (!this.isConstructor()) {
            f.g(this.type);
        }
        f.id(this.name).p('(').i();
        boolean first = true;
        for (JVar var : this.params) {
            if (!first) {
                f.p(',');
            }
            if (var.isAnnotated()) {
                f.nl();
            }
            f.b(var);
            first = false;
        }
        if (this.hasVarArgs()) {
            if (!first) {
                f.p(',');
            }
            f.g(this.varParam.type().elementType());
            f.p("... ");
            f.id(this.varParam.name());
        }
        f.o().p(')');
        if (this._throws != null && !this._throws.isEmpty()) {
            f.nl().i().p("throws").g(this._throws).nl().o();
        }
        if (this.defaultValue != null) {
            f.p("default ");
            f.g(this.defaultValue);
        }
        if (this.body != null) {
            f.s(this.body);
        } else if (!(this.outer.isInterface() || this.outer.isAnnotationTypeDeclaration() || this.mods.isAbstract() || this.mods.isNative())) {
            f.s(new JBlock());
        } else {
            f.p(';').nl();
        }
    }

    public JMods mods() {
        return this.mods;
    }

    public JMods getMods() {
        return this.mods;
    }

    @Override
    protected JCodeModel owner() {
        return this.outer.owner();
    }
}

