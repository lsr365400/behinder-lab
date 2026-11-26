/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import javax.xml.bind.annotation.XmlAttribute;

public interface XmlAttributeWriter
extends JAnnotationWriter<XmlAttribute> {
    public XmlAttributeWriter name(String var1);

    public XmlAttributeWriter namespace(String var1);

    public XmlAttributeWriter required(boolean var1);
}

