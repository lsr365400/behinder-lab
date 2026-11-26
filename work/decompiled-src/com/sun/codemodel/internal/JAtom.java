/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpressionImpl;
import com.sun.codemodel.internal.JFormatter;

final class JAtom
extends JExpressionImpl {
    private final String what;

    JAtom(String what) {
        this.what = what;
    }

    @Override
    public void generate(JFormatter f) {
        f.p(this.what);
    }
}

