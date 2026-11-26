/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.outline;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JClassContainer;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.ClassOutline;
import com.sun.tools.internal.xjc.outline.ElementOutline;
import com.sun.tools.internal.xjc.outline.EnumOutline;
import com.sun.tools.internal.xjc.outline.FieldOutline;
import com.sun.tools.internal.xjc.outline.PackageOutline;
import com.sun.tools.internal.xjc.util.CodeModelClassFactory;
import java.util.Collection;

public interface Outline {
    public Model getModel();

    public JCodeModel getCodeModel();

    public FieldOutline getField(CPropertyInfo var1);

    public PackageOutline getPackageContext(JPackage var1);

    public Collection<? extends ClassOutline> getClasses();

    public ClassOutline getClazz(CClassInfo var1);

    public ElementOutline getElement(CElementInfo var1);

    public EnumOutline getEnum(CEnumLeafInfo var1);

    public Collection<EnumOutline> getEnums();

    public Iterable<? extends PackageOutline> getAllPackageContexts();

    public CodeModelClassFactory getClassFactory();

    public ErrorReceiver getErrorReceiver();

    public JClassContainer getContainer(CClassInfoParent var1, Aspect var2);

    public JType resolve(CTypeRef var1, Aspect var2);

    public JClass addRuntime(Class var1);
}

