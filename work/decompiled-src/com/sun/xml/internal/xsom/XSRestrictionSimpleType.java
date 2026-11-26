/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSSimpleType;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public interface XSRestrictionSimpleType
extends XSSimpleType {
    public Iterator<XSFacet> iterateDeclaredFacets();

    public Collection<? extends XSFacet> getDeclaredFacets();

    public XSFacet getDeclaredFacet(String var1);

    public List<XSFacet> getDeclaredFacets(String var1);
}

