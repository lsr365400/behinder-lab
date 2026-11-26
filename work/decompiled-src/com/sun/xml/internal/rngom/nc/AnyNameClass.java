/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

final class AnyNameClass
extends NameClass {
    protected AnyNameClass() {
    }

    @Override
    public boolean contains(QName name) {
        return true;
    }

    @Override
    public int containsSpecificity(QName name) {
        return 0;
    }

    public boolean equals(Object obj) {
        return obj == this;
    }

    public int hashCode() {
        return AnyNameClass.class.hashCode();
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitAnyName();
    }

    @Override
    public boolean isOpen() {
        return true;
    }
}

