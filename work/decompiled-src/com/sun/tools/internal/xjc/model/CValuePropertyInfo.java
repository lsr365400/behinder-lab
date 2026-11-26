/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CSingleTypePropertyInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.PropertyKind;
import com.sun.xml.internal.bind.v2.model.core.ValuePropertyInfo;
import com.sun.xml.internal.xsom.XSComponent;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CValuePropertyInfo
extends CSingleTypePropertyInfo
implements ValuePropertyInfo<NType, NClass> {
    public CValuePropertyInfo(String name, XSComponent source2, CCustomizations customizations, Locator locator, TypeUse type, QName typeName) {
        super(name, type, typeName, source2, customizations, locator);
    }

    @Override
    public final PropertyKind kind() {
        return PropertyKind.VALUE;
    }

    @Override
    public <V> V accept(CPropertyVisitor<V> visitor) {
        return visitor.onValue(this);
    }
}

