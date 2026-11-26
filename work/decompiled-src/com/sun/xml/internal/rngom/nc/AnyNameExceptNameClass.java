/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

public class AnyNameExceptNameClass
extends NameClass {
    private final NameClass nameClass;

    public AnyNameExceptNameClass(NameClass nameClass) {
        this.nameClass = nameClass;
    }

    @Override
    public boolean contains(QName name) {
        return !this.nameClass.contains(name);
    }

    @Override
    public int containsSpecificity(QName name) {
        return this.contains(name) ? 0 : -1;
    }

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof AnyNameExceptNameClass)) {
            return false;
        }
        return this.nameClass.equals(((AnyNameExceptNameClass)obj).nameClass);
    }

    public int hashCode() {
        return ~this.nameClass.hashCode();
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitAnyNameExcept(this.nameClass);
    }

    @Override
    public boolean isOpen() {
        return true;
    }
}

