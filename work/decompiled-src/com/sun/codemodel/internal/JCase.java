/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;

public final class JCase
implements JStatement {
    private JExpression label;
    private JBlock body = null;
    private boolean isDefaultCase = false;

    JCase(JExpression label) {
        this(label, false);
    }

    JCase(JExpression label, boolean isDefaultCase) {
        this.label = label;
        this.isDefaultCase = isDefaultCase;
    }

    public JExpression label() {
        return this.label;
    }

    public JBlock body() {
        if (this.body == null) {
            this.body = new JBlock(false, true);
        }
        return this.body;
    }

    @Override
    public void state(JFormatter f) {
        f.i();
        if (!this.isDefaultCase) {
            f.p("case ").g(this.label).p(':').nl();
        } else {
            f.p("default:").nl();
        }
        if (this.body != null) {
            f.s(this.body);
        }
        f.o();
    }
}

