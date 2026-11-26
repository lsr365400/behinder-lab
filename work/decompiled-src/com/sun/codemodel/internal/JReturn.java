/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;

class JReturn
implements JStatement {
    private JExpression expr;

    JReturn(JExpression expr) {
        this.expr = expr;
    }

    @Override
    public void state(JFormatter f) {
        f.p("return ");
        if (this.expr != null) {
            f.g(this.expr);
        }
        f.p(';').nl();
    }
}

