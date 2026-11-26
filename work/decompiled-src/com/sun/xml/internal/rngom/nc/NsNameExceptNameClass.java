/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

public class NsNameExceptNameClass
extends NameClass {
    private final NameClass nameClass;
    private final String namespaceURI;

    public NsNameExceptNameClass(String namespaceURI, NameClass nameClass) {
        this.namespaceURI = namespaceURI;
        this.nameClass = nameClass;
    }

    @Override
    public boolean contains(QName name) {
        return this.namespaceURI.equals(name.getNamespaceURI()) && !this.nameClass.contains(name);
    }

    @Override
    public int containsSpecificity(QName name) {
        return this.contains(name) ? 1 : -1;
    }

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof NsNameExceptNameClass)) {
            return false;
        }
        NsNameExceptNameClass other = (NsNameExceptNameClass)obj;
        return this.namespaceURI.equals(other.namespaceURI) && this.nameClass.equals(other.nameClass);
    }

    public int hashCode() {
        return this.namespaceURI.hashCode() ^ this.nameClass.hashCode();
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitNsNameExcept(this.namespaceURI, this.nameClass);
    }

    @Override
    public boolean isOpen() {
        return true;
    }
}

