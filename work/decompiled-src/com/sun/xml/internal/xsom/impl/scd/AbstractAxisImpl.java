/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.scd;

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
import com.sun.xml.internal.xsom.impl.scd.Axis;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import java.util.Iterator;

abstract class AbstractAxisImpl<T extends XSComponent>
implements Axis<T>,
XSFunction<Iterator<T>> {
    AbstractAxisImpl() {
    }

    protected final Iterator<T> singleton(T t2) {
        return Iterators.singleton(t2);
    }

    protected final Iterator<T> union(T ... items) {
        return new Iterators.Array<T>(items);
    }

    protected final Iterator<T> union(Iterator<? extends T> first, Iterator<? extends T> second) {
        return new Iterators.Union<T>(first, second);
    }

    @Override
    public Iterator<T> iterator(XSComponent contextNode) {
        return (Iterator)contextNode.apply(this);
    }

    public String getName() {
        return this.toString();
    }

    @Override
    public Iterator<T> iterator(Iterator<? extends XSComponent> contextNodes) {
        return new Iterators.Map<T, XSComponent>(contextNodes){

            @Override
            protected Iterator<? extends T> apply(XSComponent u) {
                return AbstractAxisImpl.this.iterator(u);
            }
        };
    }

    @Override
    public boolean isModelGroup() {
        return false;
    }

    @Override
    public Iterator<T> annotation(XSAnnotation ann) {
        return this.empty();
    }

    @Override
    public Iterator<T> attGroupDecl(XSAttGroupDecl decl) {
        return this.empty();
    }

    @Override
    public Iterator<T> attributeDecl(XSAttributeDecl decl) {
        return this.empty();
    }

    @Override
    public Iterator<T> attributeUse(XSAttributeUse use) {
        return this.empty();
    }

    @Override
    public Iterator<T> complexType(XSComplexType type) {
        XSParticle p = type.getContentType().asParticle();
        if (p != null) {
            return this.particle(p);
        }
        return this.empty();
    }

    @Override
    public Iterator<T> schema(XSSchema schema) {
        return this.empty();
    }

    @Override
    public Iterator<T> facet(XSFacet facet2) {
        return this.empty();
    }

    @Override
    public Iterator<T> notation(XSNotation notation2) {
        return this.empty();
    }

    @Override
    public Iterator<T> identityConstraint(XSIdentityConstraint decl) {
        return this.empty();
    }

    @Override
    public Iterator<T> xpath(XSXPath xpath2) {
        return this.empty();
    }

    @Override
    public Iterator<T> simpleType(XSSimpleType simpleType2) {
        return this.empty();
    }

    @Override
    public Iterator<T> particle(XSParticle particle2) {
        return this.empty();
    }

    @Override
    public Iterator<T> empty(XSContentType empty) {
        return this.empty();
    }

    @Override
    public Iterator<T> wildcard(XSWildcard wc) {
        return this.empty();
    }

    @Override
    public Iterator<T> modelGroupDecl(XSModelGroupDecl decl) {
        return this.empty();
    }

    @Override
    public Iterator<T> modelGroup(XSModelGroup group2) {
        return new Iterators.Map<T, XSParticle>(group2.iterator()){

            @Override
            protected Iterator<? extends T> apply(XSParticle p) {
                return AbstractAxisImpl.this.particle(p);
            }
        };
    }

    @Override
    public Iterator<T> elementDecl(XSElementDecl decl) {
        return this.empty();
    }

    protected final Iterator<T> empty() {
        return Iterators.empty();
    }
}

