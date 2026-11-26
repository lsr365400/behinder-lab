/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSRestrictionSimpleType;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.xml.sax.Locator;

public class RestrictionSimpleTypeImpl
extends SimpleTypeImpl
implements XSRestrictionSimpleType {
    private final List<XSFacet> facets = new ArrayList<XSFacet>();

    public RestrictionSimpleTypeImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous, Set<XSVariety> finalSet, Ref.SimpleType _baseType) {
        super(_parent, _annon, _loc, _fa, _name, _anonymous, finalSet, _baseType);
    }

    public void addFacet(XSFacet facet2) {
        this.facets.add(facet2);
    }

    @Override
    public Iterator<XSFacet> iterateDeclaredFacets() {
        return this.facets.iterator();
    }

    @Override
    public Collection<? extends XSFacet> getDeclaredFacets() {
        return this.facets;
    }

    @Override
    public XSFacet getDeclaredFacet(String name) {
        int len = this.facets.size();
        for (int i = 0; i < len; ++i) {
            XSFacet f = this.facets.get(i);
            if (!f.getName().equals(name)) continue;
            return f;
        }
        return null;
    }

    @Override
    public List<XSFacet> getDeclaredFacets(String name) {
        ArrayList<XSFacet> r = new ArrayList<XSFacet>();
        for (XSFacet f : this.facets) {
            if (!f.getName().equals(name)) continue;
            r.add(f);
        }
        return r;
    }

    @Override
    public XSFacet getFacet(String name) {
        XSFacet f = this.getDeclaredFacet(name);
        if (f != null) {
            return f;
        }
        return this.getSimpleBaseType().getFacet(name);
    }

    @Override
    public List<XSFacet> getFacets(String name) {
        List<XSFacet> f = this.getDeclaredFacets(name);
        if (!f.isEmpty()) {
            return f;
        }
        return this.getSimpleBaseType().getFacets(name);
    }

    @Override
    public XSVariety getVariety() {
        return this.getSimpleBaseType().getVariety();
    }

    @Override
    public XSSimpleType getPrimitiveType() {
        if (this.isPrimitive()) {
            return this;
        }
        return this.getSimpleBaseType().getPrimitiveType();
    }

    @Override
    public boolean isPrimitive() {
        return this.getSimpleBaseType() == this.getOwnerSchema().getRoot().anySimpleType;
    }

    @Override
    public void visit(XSSimpleTypeVisitor visitor) {
        visitor.restrictionSimpleType(this);
    }

    public Object apply(XSSimpleTypeFunction function) {
        return function.restrictionSimpleType(this);
    }

    @Override
    public boolean isRestriction() {
        return true;
    }

    @Override
    public XSRestrictionSimpleType asRestriction() {
        return this;
    }
}

