/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.xmlschema.GElement;
import com.sun.xml.internal.xsom.XSElementDecl;
import javax.xml.namespace.QName;

final class GElementImpl
extends GElement {
    public final QName tagName;
    public final XSElementDecl decl;

    public GElementImpl(QName tagName, XSElementDecl decl) {
        this.tagName = tagName;
        this.decl = decl;
    }

    public String toString() {
        return this.tagName.toString();
    }

    @Override
    String getPropertyNameSeed() {
        return this.tagName.getLocalPart();
    }
}

