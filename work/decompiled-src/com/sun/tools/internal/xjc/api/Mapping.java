/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import java.util.List;
import javax.xml.namespace.QName;

public interface Mapping {
    public QName getElement();

    public TypeAndAnnotation getType();

    public List<? extends Property> getWrapperStyleDrilldown();
}

