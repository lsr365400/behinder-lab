/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model.nav;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;

final class NParameterizedType
implements NClass {
    final NClass rawType;
    final NType[] args;

    NParameterizedType(NClass rawType, NType[] args2) {
        this.rawType = rawType;
        this.args = args2;
        assert (args2.length > 0);
    }

    @Override
    public JClass toType(Outline o, Aspect aspect) {
        JClass r = this.rawType.toType(o, aspect);
        for (NType arg : this.args) {
            r = r.narrow(arg.toType(o, aspect).boxify());
        }
        return r;
    }

    @Override
    public boolean isAbstract() {
        return this.rawType.isAbstract();
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    @Override
    public String fullName() {
        StringBuilder buf = new StringBuilder();
        buf.append(this.rawType.fullName());
        buf.append('<');
        for (int i = 0; i < this.args.length; ++i) {
            if (i != 0) {
                buf.append(',');
            }
            buf.append(this.args[i].fullName());
        }
        buf.append('>');
        return buf.toString();
    }
}

