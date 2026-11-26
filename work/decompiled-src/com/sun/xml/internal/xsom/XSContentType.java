/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;

public interface XSContentType
extends XSComponent {
    public XSSimpleType asSimpleType();

    public XSParticle asParticle();

    public XSContentType asEmpty();

    public <T> T apply(XSContentTypeFunction<T> var1);

    public void visit(XSContentTypeVisitor var1);
}

