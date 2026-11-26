/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JType;

final class JCast
extends JExpressionImpl {
    private final JType type;
    private final JExpression object;

    JCast(JType type, JExpression object) {
        this.type = type;
        this.object = object;
    }

    @Override
    public void generate(JFormatter f) {
        f.p("((").g(this.type).p(')').g(this.object).p(')');
    }
}

