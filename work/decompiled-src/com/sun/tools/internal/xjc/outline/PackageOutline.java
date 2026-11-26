/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.outline;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.generator.bean.ObjectFactoryGenerator;
import com.sun.tools.internal.xjc.outline.ClassOutline;
import java.util.Set;
import javax.xml.bind.annotation.XmlNsForm;

public interface PackageOutline {
    public JPackage _package();

    public JDefinedClass objectFactory();

    public ObjectFactoryGenerator objectFactoryGenerator();

    public Set<? extends ClassOutline> getClasses();

    public String getMostUsedNamespaceURI();

    public XmlNsForm getElementFormDefault();

    public XmlNsForm getAttributeFormDefault();
}

