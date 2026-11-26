/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAssignmentTarget;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;

final class JArrayCompRef
extends JExpressionImpl
implements JAssignmentTarget {
    private final JExpression array;
    private final JExpression index;

    JArrayCompRef(JExpression array, JExpression index) {
        if (array == null || index == null) {
            throw new NullPointerException();
        }
        this.array = array;
        this.index = index;
    }

    @Override
    public void generate(JFormatter f) {
        f.g(this.array).p('[').g(this.index).p(']');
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

