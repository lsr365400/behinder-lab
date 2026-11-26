/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.visitor.XSFunction;

public class XSFinder
implements XSFunction<Boolean> {
    public final boolean find(XSComponent c) {
        return c.apply(this);
    }

    @Override
    public Boolean annotation(XSAnnotation ann) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean attGroupDecl(XSAttGroupDecl decl) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean attributeDecl(XSAttributeDecl decl) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean attributeUse(XSAttributeUse use) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean complexType(XSComplexType type) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean schema(XSSchema schema) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean facet(XSFacet facet2) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean notation(XSNotation notation2) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean simpleType(XSSimpleType simpleType2) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean particle(XSParticle particle2) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean empty(XSContentType empty) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean wildcard(XSWildcard wc) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean modelGroupDecl(XSModelGroupDecl decl) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean modelGroup(XSModelGroup group2) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean elementDecl(XSElementDecl decl) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean identityConstraint(XSIdentityConstraint decl) {
        return Boolean.FALSE;
    }

    @Override
    public Boolean xpath(XSXPath xpath2) {
        return Boolean.FALSE;
    }
}

