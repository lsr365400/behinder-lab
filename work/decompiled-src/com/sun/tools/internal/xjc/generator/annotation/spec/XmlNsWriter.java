/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import javax.xml.bind.annotation.XmlNs;

public interface XmlNsWriter
extends JAnnotationWriter<XmlNs> {
    public XmlNsWriter prefix(String var1);

    public XmlNsWriter namespaceURI(String var1);
}

