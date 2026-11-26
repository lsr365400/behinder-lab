/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.impl.s2j;

import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import com.sun.tools.internal.xjc.api.impl.s2j.AbstractMappingImpl;
import com.sun.tools.internal.xjc.api.impl.s2j.JAXBModelImpl;
import com.sun.tools.internal.xjc.api.impl.s2j.TypeAndAnnotationImpl;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import java.util.List;

final class BeanMappingImpl
extends AbstractMappingImpl<CClassInfo> {
    private final TypeAndAnnotationImpl taa;

    BeanMappingImpl(JAXBModelImpl parent, CClassInfo classInfo) {
        super(parent, classInfo);
        this.taa = new TypeAndAnnotationImpl(this.parent.outline, (TypeUse)((Object)this.clazz));
        assert (classInfo.isElement());
    }

    @Override
    public TypeAndAnnotation getType() {
        return this.taa;
    }

    public final String getTypeClass() {
        return this.getClazz();
    }

    @Override
    public List<Property> calcDrilldown() {
        if (!((CClassInfo)this.clazz).isOrdered()) {
            return null;
        }
        return this.buildDrilldown((CClassInfo)this.clazz);
    }
}

