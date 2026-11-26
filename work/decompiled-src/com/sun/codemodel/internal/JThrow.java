/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;

class JThrow
implements JStatement {
    private JExpression expr;

    JThrow(JExpression expr) {
        this.expr = expr;
    }

    @Override
    public void state(JFormatter f) {
        f.p("throw");
        f.g(this.expr);
        f.p(';').nl();
    }
}

