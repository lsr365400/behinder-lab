/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.outline;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.istack.internal.NotNull;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.outline.EnumConstantOutline;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.outline.PackageOutline;
import java.util.ArrayList;
import java.util.List;

public abstract class EnumOutline {
    public final CEnumLeafInfo target;
    public final JDefinedClass clazz;
    public final List<EnumConstantOutline> constants = new ArrayList<EnumConstantOutline>();

    @NotNull
    public PackageOutline _package() {
        return this.parent().getPackageContext(this.clazz._package());
    }

    @NotNull
    public abstract Outline parent();

    protected EnumOutline(CEnumLeafInfo target, JDefinedClass clazz) {
        this.target = target;
        this.clazz = clazz;
    }
}

