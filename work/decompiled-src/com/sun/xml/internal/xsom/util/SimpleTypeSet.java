/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.util.TypeSet;
import java.util.Set;

public class SimpleTypeSet
extends TypeSet {
    private final Set typeSet;

    public SimpleTypeSet(Set s) {
        this.typeSet = s;
    }

    @Override
    public boolean contains(XSType type) {
        return this.typeSet.contains(type);
    }
}

