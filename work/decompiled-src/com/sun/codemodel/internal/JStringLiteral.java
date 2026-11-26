/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;

public class JStringLiteral
extends JExpressionImpl {
    public final String str;

    JStringLiteral(String what) {
        this.str = what;
    }

    @Override
    public void generate(JFormatter f) {
        f.p(JExpr.quotify('\"', this.str));
    }
}

