/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlElement;

public interface XmlElementWriter
extends JAnnotationWriter<XmlElement> {
    public XmlElementWriter name(String var1);

    public XmlElementWriter type(Class var1);

    public XmlElementWriter type(JType var1);

    public XmlElementWriter namespace(String var1);

    public XmlElementWriter defaultValue(String var1);

    public XmlElementWriter required(boolean var1);

    public XmlElementWriter nillable(boolean var1);
}

