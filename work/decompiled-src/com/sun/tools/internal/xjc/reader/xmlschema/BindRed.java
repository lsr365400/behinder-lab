/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.ColorBinder;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeFieldBuilder;
import com.sun.xml.internal.bind.v2.TODO;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSWildcard;

public final class BindRed
extends ColorBinder {
    private final ComplexTypeFieldBuilder ctBuilder = Ring.get(ComplexTypeFieldBuilder.class);

    @Override
    public void complexType(XSComplexType ct) {
        this.ctBuilder.build(ct);
    }

    @Override
    public void wildcard(XSWildcard xsWildcard) {
        TODO.checkSpec();
        throw new UnsupportedOperationException();
    }

    @Override
    public void elementDecl(XSElementDecl e) {
        SimpleTypeBuilder stb = Ring.get(SimpleTypeBuilder.class);
        stb.refererStack.push(e);
        this.builder.ying(e.getType(), e);
        stb.refererStack.pop();
    }

    @Override
    public void simpleType(XSSimpleType type) {
        SimpleTypeBuilder stb = Ring.get(SimpleTypeBuilder.class);
        stb.refererStack.push(type);
        this.createSimpleTypeProperty(type, "Value");
        stb.refererStack.pop();
    }

    @Override
    public void attGroupDecl(XSAttGroupDecl ag) {
        throw new IllegalStateException();
    }

    @Override
    public void attributeDecl(XSAttributeDecl ad) {
        throw new IllegalStateException();
    }

    @Override
    public void attributeUse(XSAttributeUse au) {
        throw new IllegalStateException();
    }

    @Override
    public void empty(XSContentType xsContentType) {
        throw new IllegalStateException();
    }

    @Override
    public void modelGroupDecl(XSModelGroupDecl xsModelGroupDecl) {
        throw new IllegalStateException();
    }

    @Override
    public void modelGroup(XSModelGroup xsModelGroup) {
        throw new IllegalStateException();
    }

    @Override
    public void particle(XSParticle p) {
        throw new IllegalStateException();
    }
}

