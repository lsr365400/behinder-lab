/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.outline;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.istack.internal.NotNull;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.outline.FieldOutline;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.outline.PackageOutline;
import java.util.List;

public abstract class ClassOutline {
    @NotNull
    public final CClassInfo target;
    @NotNull
    public final JDefinedClass ref;
    @NotNull
    public final JDefinedClass implClass;
    @NotNull
    public final JClass implRef;

    @NotNull
    public abstract Outline parent();

    @NotNull
    public PackageOutline _package() {
        return this.parent().getPackageContext(this.ref._package());
    }

    protected ClassOutline(CClassInfo _target, JDefinedClass exposedClass, JClass implRef, JDefinedClass _implClass) {
        this.target = _target;
        this.ref = exposedClass;
        this.implRef = implRef;
        this.implClass = _implClass;
    }

    public final FieldOutline[] getDeclaredFields() {
        List<CPropertyInfo> props = this.target.getProperties();
        FieldOutline[] fr = new FieldOutline[props.size()];
        for (int i = 0; i < fr.length; ++i) {
            fr[i] = this.parent().getField(props.get(i));
        }
        return fr;
    }

    public final ClassOutline getSuperClass() {
        CClassInfo s = this.target.getBaseClass();
        if (s == null) {
            return null;
        }
        return this.parent().getClazz(s);
    }
}

