/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.impl.s2j;

import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.api.Mapping;
import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.impl.s2j.ElementAdapter;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.outline.FieldOutline;
import javax.xml.namespace.QName;

public final class PropertyImpl
implements Property {
    protected final FieldOutline fr;
    protected final QName elementName;
    protected final Mapping parent;
    protected final JCodeModel codeModel;

    PropertyImpl(Mapping parent, FieldOutline fr, QName elementName) {
        this.parent = parent;
        this.fr = fr;
        this.elementName = elementName;
        this.codeModel = fr.getRawType().owner();
    }

    @Override
    public final String name() {
        return this.fr.getPropertyInfo().getName(false);
    }

    @Override
    public final QName rawName() {
        CElementInfo eInfo;
        if (this.fr instanceof ElementAdapter && (eInfo = ((ElementAdapter)this.fr).ei) != null && eInfo.getProperty() != null) {
            return eInfo.getProperty().getTypes().get(0).getTypeName();
        }
        return null;
    }

    @Override
    public final QName elementName() {
        return this.elementName;
    }

    @Override
    public final JType type() {
        return this.fr.getRawType();
    }
}

