/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAttributePropertyInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CValuePropertyInfo;

public interface CPropertyVisitor<V> {
    public V onElement(CElementPropertyInfo var1);

    public V onAttribute(CAttributePropertyInfo var1);

    public V onValue(CValuePropertyInfo var1);

    public V onReference(CReferencePropertyInfo var1);
}

