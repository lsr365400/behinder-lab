/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JOp;
import com.sun.codemodel.internal.JStatement;

public class JConditional
implements JStatement {
    private JExpression test = null;
    private JBlock _then = new JBlock();
    private JBlock _else = null;

    JConditional(JExpression test) {
        this.test = test;
    }

    public JBlock _then() {
        return this._then;
    }

    public JBlock _else() {
        if (this._else == null) {
            this._else = new JBlock();
        }
        return this._else;
    }

    public JConditional _elseif(JExpression boolExp) {
        return this._else()._if(boolExp);
    }

    @Override
    public void state(JFormatter f) {
        if (this.test == JExpr.TRUE) {
            this._then.generateBody(f);
            return;
        }
        if (this.test == JExpr.FALSE) {
            this._else.generateBody(f);
            return;
        }
        if (JOp.hasTopOp(this.test)) {
            f.p("if ").g(this.test);
        } else {
            f.p("if (").g(this.test).p(')');
        }
        f.g(this._then);
        if (this._else != null) {
            f.p("else").g(this._else);
        }
        f.nl();
    }
}

