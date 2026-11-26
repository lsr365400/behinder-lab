/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JFormatter;

class JAnonymousClass
extends JDefinedClass {
    private final JClass base;

    JAnonymousClass(JClass _base) {
        super(_base.owner(), 0, null);
        this.base = _base;
    }

    @Override
    public String fullName() {
        return this.base.fullName();
    }

    @Override
    public void generate(JFormatter f) {
        f.t(this.base);
    }
}

