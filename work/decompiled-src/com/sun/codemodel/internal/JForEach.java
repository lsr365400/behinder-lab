/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JStatement;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;

public final class JForEach
implements JStatement {
    private final JType type;
    private final String var;
    private JBlock body = null;
    private final JExpression collection;
    private final JVar loopVar;

    public JForEach(JType vartype, String variable, JExpression collection) {
        this.type = vartype;
        this.var = variable;
        this.collection = collection;
        this.loopVar = new JVar(JMods.forVar(0), this.type, this.var, collection);
    }

    public JVar var() {
        return this.loopVar;
    }

    public JBlock body() {
        if (this.body == null) {
            this.body = new JBlock();
        }
        return this.body;
    }

    @Override
    public void state(JFormatter f) {
        f.p("for (");
        f.g(this.type).id(this.var).p(": ").g(this.collection);
        f.p(')');
        if (this.body != null) {
            f.g(this.body).nl();
        } else {
            f.p(';').nl();
        }
    }
}

