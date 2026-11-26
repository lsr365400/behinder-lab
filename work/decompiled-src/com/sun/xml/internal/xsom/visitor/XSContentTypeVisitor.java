/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;

public interface XSContentTypeVisitor {
    public void simpleType(XSSimpleType var1);

    public void particle(XSParticle var1);

    public void empty(XSContentType var1);
}

