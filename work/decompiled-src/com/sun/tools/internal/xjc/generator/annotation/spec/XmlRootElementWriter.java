/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import javax.xml.bind.annotation.XmlRootElement;

public interface XmlRootElementWriter
extends JAnnotationWriter<XmlRootElement> {
    public XmlRootElementWriter name(String var1);

    public XmlRootElementWriter namespace(String var1);
}

