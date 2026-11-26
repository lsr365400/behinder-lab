/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSSimpleType;

public interface XSUnionSimpleType
extends XSSimpleType,
Iterable<XSSimpleType> {
    public XSSimpleType getMember(int var1);

    public int getMemberSize();
}

