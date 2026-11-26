/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSListSimpleType;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.xml.sax.Locator;

public class ListSimpleTypeImpl
extends SimpleTypeImpl
implements XSListSimpleType {
    private final Ref.SimpleType itemType;

    public ListSimpleTypeImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous, Set<XSVariety> finalSet, Ref.SimpleType _itemType) {
        super(_parent, _annon, _loc, _fa, _name, _anonymous, finalSet, _parent.getSchema().parent.anySimpleType);
        this.itemType = _itemType;
    }

    @Override
    public XSSimpleType getItemType() {
        return this.itemType.getType();
    }

    @Override
    public void visit(XSSimpleTypeVisitor visitor) {
        visitor.listSimpleType(this);
    }

    public Object apply(XSSimpleTypeFunction function) {
        return function.listSimpleType(this);
    }

    @Override
    public XSFacet getFacet(String name) {
        return null;
    }

    @Override
    public List<XSFacet> getFacets(String name) {
        return Collections.EMPTY_LIST;
    }

    @Override
    public XSVariety getVariety() {
        return XSVariety.LIST;
    }

    @Override
    public XSSimpleType getPrimitiveType() {
        return null;
    }

    @Override
    public XSListSimpleType getBaseListType() {
        return this;
    }

    @Override
    public boolean isList() {
        return true;
    }

    @Override
    public XSListSimpleType asList() {
        return this;
    }
}

