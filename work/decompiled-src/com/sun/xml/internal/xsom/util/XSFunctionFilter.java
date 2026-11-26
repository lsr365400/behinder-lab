/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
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

public class XSFunctionFilter<T>
implements XSFunction<T> {
    protected XSFunction<T> core;

    public XSFunctionFilter(XSFunction<T> _core) {
        this.core = _core;
    }

    public XSFunctionFilter() {
    }

    @Override
    public T annotation(XSAnnotation ann) {
        return this.core.annotation(ann);
    }

    @Override
    public T attGroupDecl(XSAttGroupDecl decl) {
        return this.core.attGroupDecl(decl);
    }

    @Override
    public T attributeDecl(XSAttributeDecl decl) {
        return this.core.attributeDecl(decl);
    }

    @Override
    public T attributeUse(XSAttributeUse use) {
        return this.core.attributeUse(use);
    }

    @Override
    public T complexType(XSComplexType type) {
        return this.core.complexType(type);
    }

    @Override
    public T schema(XSSchema schema) {
        return this.core.schema(schema);
    }

    @Override
    public T facet(XSFacet facet2) {
        return this.core.facet(facet2);
    }

    @Override
    public T notation(XSNotation notation2) {
        return this.core.notation(notation2);
    }

    @Override
    public T simpleType(XSSimpleType simpleType2) {
        return this.core.simpleType(simpleType2);
    }

    @Override
    public T particle(XSParticle particle2) {
        return this.core.particle(particle2);
    }

    @Override
    public T empty(XSContentType empty) {
        return this.core.empty(empty);
    }

    @Override
    public T wildcard(XSWildcard wc) {
        return this.core.wildcard(wc);
    }

    @Override
    public T modelGroupDecl(XSModelGroupDecl decl) {
        return this.core.modelGroupDecl(decl);
    }

    @Override
    public T modelGroup(XSModelGroup group2) {
        return this.core.modelGroup(group2);
    }

    @Override
    public T elementDecl(XSElementDecl decl) {
        return this.core.elementDecl(decl);
    }

    @Override
    public T identityConstraint(XSIdentityConstraint decl) {
        return this.core.identityConstraint(decl);
    }

    @Override
    public T xpath(XSXPath xpath2) {
        return this.core.xpath(xpath2);
    }
}

