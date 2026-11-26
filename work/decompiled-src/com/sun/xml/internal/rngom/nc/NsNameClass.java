/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import javax.xml.namespace.QName;

public final class NsNameClass
extends NameClass {
    private final String namespaceUri;

    public NsNameClass(String namespaceUri) {
        this.namespaceUri = namespaceUri;
    }

    @Override
    public boolean contains(QName name) {
        return this.namespaceUri.equals(name.getNamespaceURI());
    }

    @Override
    public int containsSpecificity(QName name) {
        return this.contains(name) ? 1 : -1;
    }

    public int hashCode() {
        return this.namespaceUri.hashCode();
    }

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof NsNameClass)) {
            return false;
        }
        return this.namespaceUri.equals(((NsNameClass)obj).namespaceUri);
    }

    @Override
    public <V> V accept(NameClassVisitor<V> visitor) {
        return visitor.visitNsName(this.namespaceUri);
    }

    @Override
    public boolean isOpen() {
        return true;
    }
}

