/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSUnionSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.xml.sax.Locator;

public class UnionSimpleTypeImpl
extends SimpleTypeImpl
implements XSUnionSimpleType {
    private final Ref.SimpleType[] memberTypes;

    public UnionSimpleTypeImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous, Set<XSVariety> finalSet, Ref.SimpleType[] _members) {
        super(_parent, _annon, _loc, _fa, _name, _anonymous, finalSet, _parent.getSchema().parent.anySimpleType);
        this.memberTypes = _members;
    }

    @Override
    public XSSimpleType getMember(int idx) {
        return this.memberTypes[idx].getType();
    }

    @Override
    public int getMemberSize() {
        return this.memberTypes.length;
    }

    @Override
    public Iterator<XSSimpleType> iterator() {
        return new Iterator<XSSimpleType>(){
            int idx = 0;

            @Override
            public boolean hasNext() {
                return this.idx < UnionSimpleTypeImpl.this.memberTypes.length;
            }

            @Override
            public XSSimpleType next() {
                return UnionSimpleTypeImpl.this.memberTypes[this.idx++].getType();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    public void visit(XSSimpleTypeVisitor visitor) {
        visitor.unionSimpleType(this);
    }

    public Object apply(XSSimpleTypeFunction function) {
        return function.unionSimpleType(this);
    }

    @Override
    public XSUnionSimpleType getBaseUnionType() {
        return this;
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
        return XSVariety.UNION;
    }

    @Override
    public XSSimpleType getPrimitiveType() {
        return null;
    }

    @Override
    public boolean isUnion() {
        return true;
    }

    @Override
    public XSUnionSimpleType asUnion() {
        return this;
    }
}

