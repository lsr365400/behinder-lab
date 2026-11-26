/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlType;

public interface XmlTypeWriter
extends JAnnotationWriter<XmlType> {
    public XmlTypeWriter name(String var1);

    public XmlTypeWriter namespace(String var1);

    public XmlTypeWriter propOrder(String var1);

    public XmlTypeWriter factoryClass(Class var1);

    public XmlTypeWriter factoryClass(JType var1);

    public XmlTypeWriter factoryMethod(String var1);
}

