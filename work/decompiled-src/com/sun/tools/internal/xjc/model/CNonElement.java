/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.NonElement;

public interface CNonElement
extends NonElement<NType, NClass>,
TypeUse,
CTypeInfo {
    @Override
    @Deprecated
    public CNonElement getInfo();

    @Override
    @Deprecated
    public boolean isCollection();

    @Override
    @Deprecated
    public CAdapter getAdapterUse();
}

