/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model.nav;

import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.model.nav.Utils;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import java.lang.reflect.Type;

class EagerNType
implements NType {
    final Type t;

    public EagerNType(Type type) {
        this.t = type;
        assert (this.t != null);
    }

    @Override
    public JType toType(Outline o, Aspect aspect) {
        try {
            return o.getCodeModel().parseType(this.t.toString());
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError(e.getMessage());
        }
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EagerNType)) {
            return false;
        }
        EagerNType eagerNType = (EagerNType)o;
        return this.t.equals(eagerNType.t);
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    public int hashCode() {
        return this.t.hashCode();
    }

    @Override
    public String fullName() {
        return Utils.REFLECTION_NAVIGATOR.getTypeName(this.t);
    }
}

