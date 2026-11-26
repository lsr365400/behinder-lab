/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ContentTypeImpl;
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;

public class EmptyImpl
extends ComponentImpl
implements ContentTypeImpl {
    public EmptyImpl() {
        super(null, null, null, null);
    }

    @Override
    public XSSimpleType asSimpleType() {
        return null;
    }

    @Override
    public XSParticle asParticle() {
        return null;
    }

    @Override
    public XSContentType asEmpty() {
        return this;
    }

    public Object apply(XSContentTypeFunction function) {
        return function.empty(this);
    }

    public Object apply(XSFunction function) {
        return function.empty(this);
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.empty(this);
    }

    @Override
    public void visit(XSContentTypeVisitor visitor) {
        visitor.empty(this);
    }

    @Override
    public XSContentType getContentType() {
        return this;
    }
}

