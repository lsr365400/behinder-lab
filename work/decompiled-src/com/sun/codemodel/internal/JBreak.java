/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JLabel;
import com.sun.codemodel.internal.JStatement;

final class JBreak
implements JStatement {
    private final JLabel label;

    JBreak(JLabel _label) {
        this.label = _label;
    }

    @Override
    public void state(JFormatter f) {
        if (this.label == null) {
            f.p("break;").nl();
        } else {
            f.p("break").p(this.label.label).p(';').nl();
        }
    }
}

