/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.model.AbstractCTypeInfoImpl;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.model.nav.NavigatorImpl;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.xml.internal.bind.v2.model.core.WildcardTypeInfo;
import org.w3c.dom.Element;
import org.xml.sax.Locator;

public final class CWildcardTypeInfo
extends AbstractCTypeInfoImpl
implements WildcardTypeInfo<NType, NClass> {
    public static final CWildcardTypeInfo INSTANCE = new CWildcardTypeInfo();

    private CWildcardTypeInfo() {
        super(null, null, null);
    }

    @Override
    public JType toType(Outline o, Aspect aspect) {
        return o.getCodeModel().ref(Element.class);
    }

    @Override
    public NType getType() {
        return NavigatorImpl.create(Element.class);
    }

    @Override
    public Locator getLocator() {
        return Model.EMPTY_LOCATOR;
    }
}

