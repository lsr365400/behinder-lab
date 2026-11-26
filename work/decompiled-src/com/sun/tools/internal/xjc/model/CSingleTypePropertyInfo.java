/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.xsom.XSComponent;
import java.util.Collections;
import java.util.List;
import javax.activation.MimeType;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

abstract class CSingleTypePropertyInfo
extends CPropertyInfo {
    protected final TypeUse type;
    private final QName schemaType;

    protected CSingleTypePropertyInfo(String name, TypeUse type, QName typeName, XSComponent source2, CCustomizations customizations, Locator locator) {
        super(name, type.isCollection(), source2, customizations, locator);
        this.type = type;
        this.schemaType = CSingleTypePropertyInfo.needsExplicitTypeName(type, typeName) ? typeName : null;
    }

    @Override
    public QName getSchemaType() {
        return this.schemaType;
    }

    @Override
    public final ID id() {
        return this.type.idUse();
    }

    @Override
    public final MimeType getExpectedMimeType() {
        return this.type.getExpectedMimeType();
    }

    public final List<? extends CTypeInfo> ref() {
        return Collections.singletonList(this.getTarget());
    }

    public final CNonElement getTarget() {
        CNonElement r = this.type.getInfo();
        assert (r != null);
        return r;
    }

    @Override
    public final CAdapter getAdapter() {
        return this.type.getAdapterUse();
    }

    public final CSingleTypePropertyInfo getSource() {
        return this;
    }
}

