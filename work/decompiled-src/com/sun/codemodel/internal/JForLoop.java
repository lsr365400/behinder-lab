/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JStatement;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;
import java.util.ArrayList;
import java.util.List;

public class JForLoop
implements JStatement {
    private List<Object> inits = new ArrayList<Object>();
    private JExpression test = null;
    private List<JExpression> updates = new ArrayList<JExpression>();
    private JBlock body = null;

    public JVar init(int mods, JType type, String var, JExpression e) {
        JVar v = new JVar(JMods.forVar(mods), type, var, e);
        this.inits.add(v);
        return v;
    }

    public JVar init(JType type, String var, JExpression e) {
        return this.init(0, type, var, e);
    }

    public void init(JVar v, JExpression e) {
        this.inits.add(JExpr.assign(v, e));
    }

    public void test(JExpression e) {
        this.test = e;
    }

    public void update(JExpression e) {
        this.updates.add(e);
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
        boolean first = true;
        for (Object o : this.inits) {
            if (!first) {
                f.p(',');
            }
            if (o instanceof JVar) {
                f.b((JVar)o);
            } else {
                f.g((JExpression)o);
            }
            first = false;
        }
        f.p(';').g(this.test).p(';').g(this.updates).p(')');
        if (this.body != null) {
            f.g(this.body).nl();
        } else {
            f.p(';').nl();
        }
    }
}

