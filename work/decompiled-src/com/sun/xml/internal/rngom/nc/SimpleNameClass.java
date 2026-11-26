/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

public class SimpleNameClass
extends NameClass {
    public final QName name;

    public SimpleNameClass(QName name) {
        this.name = name;
    }

    public SimpleNameClass(String nsUri, String localPart) {
        this(new QName(nsUri, localPart));
    }

    public SimpleNameClass(String nsUri, String localPart, String prefix) {
        this(new QName(nsUri, localPart, prefix));
    }

    @Override
    public boolean contains(QName name) {
        return this.name.equals(name);
    }

    @Override
    public int containsSpecificity(QName name) {
        return this.contains(name) ? 2 : -1;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof SimpleNameClass)) {
            return false;
        }
        SimpleNameClass other = (SimpleNameClass)obj;
        return this.name.equals(other.name);
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitName(this.name);
    }

    @Override
    public boolean isOpen() {
        return false;
    }
}

