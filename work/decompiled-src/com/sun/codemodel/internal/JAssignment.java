/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAssignmentTarget;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;

public class JAssignment
extends JExpressionImpl
implements JStatement {
    JAssignmentTarget lhs;
    JExpression rhs;
    String op = "";

    JAssignment(JAssignmentTarget lhs, JExpression rhs) {
        this.lhs = lhs;
        this.rhs = rhs;
    }

    JAssignment(JAssignmentTarget lhs, JExpression rhs, String op) {
        this.lhs = lhs;
        this.rhs = rhs;
        this.op = op;
    }

    @Override
    public void generate(JFormatter f) {
        f.g(this.lhs).p(this.op + '=').g(this.rhs);
    }

    @Override
    public void state(JFormatter f) {
        f.g(this).p(';').nl();
    }
}

