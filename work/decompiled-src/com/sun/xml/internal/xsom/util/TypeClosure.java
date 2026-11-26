/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.util.TypeSet;

public class TypeClosure
extends TypeSet {
    private final TypeSet typeSet;

    public TypeClosure(TypeSet typeSet) {
        this.typeSet = typeSet;
    }

    @Override
    public boolean contains(XSType type) {
        if (this.typeSet.contains(type)) {
            return true;
        }
        XSType baseType = type.getBaseType();
        if (baseType == null) {
            return false;
        }
        return this.contains(baseType);
    }
}

