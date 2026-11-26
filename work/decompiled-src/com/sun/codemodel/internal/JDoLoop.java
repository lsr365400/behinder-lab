/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JOp;
import com.sun.codemodel.internal.JStatement;

public class JDoLoop
implements JStatement {
    private JExpression test;
    private JBlock body = null;

    JDoLoop(JExpression test) {
        this.test = test;
    }

    public JBlock body() {
        if (this.body == null) {
            this.body = new JBlock();
        }
        return this.body;
    }

    @Override
    public void state(JFormatter f) {
        f.p("do");
        if (this.body != null) {
            f.g(this.body);
        } else {
            f.p("{ }");
        }
        if (JOp.hasTopOp(this.test)) {
            f.p("while ").g(this.test);
        } else {
            f.p("while (").g(this.test).p(')');
        }
        f.p(';').nl();
    }
}

