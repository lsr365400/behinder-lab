/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAssignmentTarget;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JGenerable;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;

public class JFieldRef
extends JExpressionImpl
implements JAssignmentTarget {
    private JGenerable object;
    private String name;
    private JVar var;
    private boolean explicitThis;

    JFieldRef(JExpression object, String name) {
        this((JGenerable)object, name, false);
    }

    JFieldRef(JExpression object, JVar v) {
        this((JGenerable)object, v, false);
    }

    JFieldRef(JType type, String name) {
        this((JGenerable)type, name, false);
    }

    JFieldRef(JType type, JVar v) {
        this((JGenerable)type, v, false);
    }

    JFieldRef(JGenerable object, String name, boolean explicitThis) {
        this.explicitThis = explicitThis;
        this.object = object;
        if (name.indexOf(46) >= 0) {
            throw new IllegalArgumentException("Field name contains '.': " + name);
        }
        this.name = name;
    }

    JFieldRef(JGenerable object, JVar var, boolean explicitThis) {
        this.explicitThis = explicitThis;
        this.object = object;
        this.var = var;
    }

    @Override
    public void generate(JFormatter f) {
        String name = this.name;
        if (name == null) {
            name = this.var.name();
        }
        if (this.object != null) {
            f.g(this.object).p('.').p(name);
        } else if (this.explicitThis) {
            f.p("this.").p(name);
        } else {
            f.id(name);
        }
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

