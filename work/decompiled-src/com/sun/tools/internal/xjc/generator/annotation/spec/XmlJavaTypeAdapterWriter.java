/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

public interface XmlJavaTypeAdapterWriter
extends JAnnotationWriter<XmlJavaTypeAdapter> {
    public XmlJavaTypeAdapterWriter type(Class var1);

    public XmlJavaTypeAdapterWriter type(JType var1);

    public XmlJavaTypeAdapterWriter value(Class var1);

    public XmlJavaTypeAdapterWriter value(JType var1);
}

