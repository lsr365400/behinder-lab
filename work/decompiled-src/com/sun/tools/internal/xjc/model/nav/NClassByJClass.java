/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model.nav;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;

class NClassByJClass
implements NClass {
    final JClass clazz;

    NClassByJClass(JClass clazz) {
        this.clazz = clazz;
    }

    @Override
    public JClass toType(Outline o, Aspect aspect) {
        return this.clazz;
    }

    @Override
    public boolean isAbstract() {
        return this.clazz.isAbstract();
    }

    @Override
    public boolean isBoxedType() {
        return this.clazz.getPrimitiveType() != null;
    }

    @Override
    public String fullName() {
        return this.clazz.fullName();
    }
}

