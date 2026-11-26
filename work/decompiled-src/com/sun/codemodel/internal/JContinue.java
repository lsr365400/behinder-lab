/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JLabel;
import com.sun.codemodel.internal.JStatement;

class JContinue
implements JStatement {
    private final JLabel label;

    JContinue(JLabel _label) {
        this.label = _label;
    }

    @Override
    public void state(JFormatter f) {
        if (this.label == null) {
            f.p("continue;").nl();
        } else {
            f.p("continue").p(this.label.label).p(';').nl();
        }
    }
}

