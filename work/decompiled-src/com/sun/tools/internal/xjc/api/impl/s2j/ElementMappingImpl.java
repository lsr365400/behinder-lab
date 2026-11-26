/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.impl.s2j;

import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import com.sun.tools.internal.xjc.api.impl.s2j.AbstractMappingImpl;
import com.sun.tools.internal.xjc.api.impl.s2j.JAXBModelImpl;
import com.sun.tools.internal.xjc.api.impl.s2j.TypeAndAnnotationImpl;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.TypeUseFactory;
import java.util.List;

final class ElementMappingImpl
extends AbstractMappingImpl<CElementInfo> {
    private final TypeAndAnnotation taa;

    protected ElementMappingImpl(JAXBModelImpl parent, CElementInfo elementInfo) {
        super(parent, elementInfo);
        CAdapter a;
        TypeUse t2 = ((CElementInfo)this.clazz).getContentType();
        if (((CElementInfo)this.clazz).getProperty().isCollection()) {
            t2 = TypeUseFactory.makeCollection(t2);
        }
        if ((a = ((CElementInfo)this.clazz).getProperty().getAdapter()) != null) {
            t2 = TypeUseFactory.adapt(t2, a);
        }
        this.taa = new TypeAndAnnotationImpl(parent.outline, t2);
    }

    @Override
    public TypeAndAnnotation getType() {
        return this.taa;
    }

    @Override
    public final List<Property> calcDrilldown() {
        CElementPropertyInfo p = ((CElementInfo)this.clazz).getProperty();
        if (p.getAdapter() != null) {
            return null;
        }
        if (p.isCollection()) {
            return null;
        }
        CTypeInfo typeClass = (CTypeInfo)p.ref().get(0);
        if (!(typeClass instanceof CClassInfo)) {
            return null;
        }
        CClassInfo ci = (CClassInfo)typeClass;
        if (ci.isAbstract()) {
            return null;
        }
        if (!ci.isOrdered()) {
            return null;
        }
        return this.buildDrilldown(ci);
    }
}

