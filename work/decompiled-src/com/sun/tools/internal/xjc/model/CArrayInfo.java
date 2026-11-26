/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.model.AbstractCTypeInfoImpl;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.xml.internal.bind.v2.model.core.ArrayInfo;
import com.sun.xml.internal.bind.v2.model.util.ArrayInfoUtil;
import com.sun.xml.internal.xsom.XSComponent;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CArrayInfo
extends AbstractCTypeInfoImpl
implements ArrayInfo<NType, NClass>,
CNonElement,
NType {
    private final CNonElement itemType;
    private final QName typeName;

    public CArrayInfo(Model model, CNonElement itemType, XSComponent source2, CCustomizations customizations) {
        super(model, source2, customizations);
        this.itemType = itemType;
        assert (itemType.getTypeName() != null);
        this.typeName = ArrayInfoUtil.calcArrayTypeName(itemType.getTypeName());
    }

    public CNonElement getItemType() {
        return this.itemType;
    }

    @Override
    public QName getTypeName() {
        return this.typeName;
    }

    @Override
    public boolean isSimpleType() {
        return false;
    }

    @Override
    @Deprecated
    public CNonElement getInfo() {
        return this;
    }

    @Override
    public JType toType(Outline o, Aspect aspect) {
        return this.itemType.toType(o, aspect).array();
    }

    @Override
    public NType getType() {
        return this;
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    @Override
    public String fullName() {
        return ((NType)this.itemType.getType()).fullName() + "[]";
    }

    @Override
    public Locator getLocator() {
        return Model.EMPTY_LOCATOR;
    }
}

