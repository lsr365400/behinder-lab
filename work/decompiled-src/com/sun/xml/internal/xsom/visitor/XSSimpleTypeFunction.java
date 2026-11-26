/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSListSimpleType;
import com.sun.xml.internal.xsom.XSRestrictionSimpleType;
import com.sun.xml.internal.xsom.XSUnionSimpleType;

public interface XSSimpleTypeFunction<T> {
    public T listSimpleType(XSListSimpleType var1);

    public T unionSimpleType(XSUnionSimpleType var1);

    public T restrictionSimpleType(XSRestrictionSimpleType var1);
}

