/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

final class NullNameClass
extends NameClass {
    protected NullNameClass() {
    }

    @Override
    public boolean contains(QName name) {
        return false;
    }

    @Override
    public int containsSpecificity(QName name) {
        return -1;
    }

    public int hashCode() {
        return NullNameClass.class.hashCode();
    }

    public boolean equals(Object obj) {
        return this == obj;
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitNull();
    }

    @Override
    public boolean isOpen() {
        return false;
    }

    private Object readResolve() {
        return NameClass.NULL;
    }
}

