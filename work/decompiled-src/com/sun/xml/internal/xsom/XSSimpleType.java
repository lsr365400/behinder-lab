/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSListSimpleType;
import com.sun.xml.internal.xsom.XSRestrictionSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSUnionSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor;
import java.util.List;

public interface XSSimpleType
extends XSType,
XSContentType {
    public XSSimpleType getSimpleBaseType();

    public XSVariety getVariety();

    public XSSimpleType getPrimitiveType();

    public boolean isPrimitive();

    public XSListSimpleType getBaseListType();

    public XSUnionSimpleType getBaseUnionType();

    public boolean isFinal(XSVariety var1);

    @Override
    public XSSimpleType getRedefinedBy();

    public XSFacet getFacet(String var1);

    public List<XSFacet> getFacets(String var1);

    public void visit(XSSimpleTypeVisitor var1);

    public <T> T apply(XSSimpleTypeFunction<T> var1);

    public boolean isRestriction();

    public boolean isList();

    public boolean isUnion();

    public XSRestrictionSimpleType asRestriction();

    public XSListSimpleType asList();

    public XSUnionSimpleType asUnion();
}

