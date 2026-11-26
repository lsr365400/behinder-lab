/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JType;
import java.util.ArrayList;
import java.util.List;

public final class JArray
extends JExpressionImpl {
    private final JType type;
    private final JExpression size;
    private List<JExpression> exprs = null;

    public JArray add(JExpression e) {
        if (this.exprs == null) {
            this.exprs = new ArrayList<JExpression>();
        }
        this.exprs.add(e);
        return this;
    }

    JArray(JType type, JExpression size) {
        this.type = type;
        this.size = size;
    }

    @Override
    public void generate(JFormatter f) {
        int arrayCount = 0;
        JType t2 = this.type;
        while (t2.isArray()) {
            t2 = t2.elementType();
            ++arrayCount;
        }
        f.p("new").g(t2).p('[');
        if (this.size != null) {
            f.g(this.size);
        }
        f.p(']');
        for (int i = 0; i < arrayCount; ++i) {
            f.p("[]");
        }
        if (this.size == null || this.exprs != null) {
            f.p('{');
        }
        if (this.exprs != null) {
            f.g(this.exprs);
        } else {
            f.p(' ');
        }
        if (this.size == null || this.exprs != null) {
            f.p('}');
        }
    }
}

