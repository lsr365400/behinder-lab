/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CSingleTypePropertyInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.AttributePropertyInfo;
import com.sun.xml.internal.bind.v2.model.core.PropertyKind;
import com.sun.xml.internal.xsom.XSComponent;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CAttributePropertyInfo
extends CSingleTypePropertyInfo
implements AttributePropertyInfo<NType, NClass> {
    private final QName attName;
    private final boolean isRequired;

    public CAttributePropertyInfo(String name, XSComponent source2, CCustomizations customizations, Locator locator, QName attName, TypeUse type, @Nullable QName typeName, boolean required) {
        super(name, type, typeName, source2, customizations, locator);
        this.isRequired = required;
        this.attName = attName;
    }

    @Override
    public boolean isRequired() {
        return this.isRequired;
    }

    @Override
    public QName getXmlName() {
        return this.attName;
    }

    @Override
    public boolean isUnboxable() {
        if (!this.isRequired) {
            return false;
        }
        return super.isUnboxable();
    }

    @Override
    public boolean isOptionalPrimitive() {
        return !this.isRequired && super.isUnboxable();
    }

    @Override
    public <V> V accept(CPropertyVisitor<V> visitor) {
        return visitor.onAttribute(this);
    }

    @Override
    public final PropertyKind kind() {
        return PropertyKind.ATTRIBUTE;
    }
}

