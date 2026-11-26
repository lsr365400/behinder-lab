/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JCase;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JOp;
import com.sun.codemodel.internal.JStatement;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class JSwitch
implements JStatement {
    private JExpression test;
    private List<JCase> cases = new ArrayList<JCase>();
    private JCase defaultCase = null;

    JSwitch(JExpression test) {
        this.test = test;
    }

    public JExpression test() {
        return this.test;
    }

    public Iterator<JCase> cases() {
        return this.cases.iterator();
    }

    public JCase _case(JExpression label) {
        JCase c = new JCase(label);
        this.cases.add(c);
        return c;
    }

    public JCase _default() {
        this.defaultCase = new JCase(null, true);
        return this.defaultCase;
    }

    @Override
    public void state(JFormatter f) {
        if (JOp.hasTopOp(this.test)) {
            f.p("switch ").g(this.test).p(" {").nl();
        } else {
            f.p("switch (").g(this.test).p(')').p(" {").nl();
        }
        for (JCase c : this.cases) {
            f.s(c);
        }
        if (this.defaultCase != null) {
            f.s(this.defaultCase);
        }
        f.p('}').nl();
    }
}

