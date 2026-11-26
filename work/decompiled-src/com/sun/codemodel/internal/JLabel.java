/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;

public class JLabel
implements JStatement {
    final String label;

    JLabel(String _label) {
        this.label = _label;
    }

    @Override
    public void state(JFormatter f) {
        f.p(this.label + ':').nl();
    }
}

