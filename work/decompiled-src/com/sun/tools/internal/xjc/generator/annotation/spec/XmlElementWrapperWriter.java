/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import javax.xml.bind.annotation.XmlElementWrapper;

public interface XmlElementWrapperWriter
extends JAnnotationWriter<XmlElementWrapper> {
    public XmlElementWrapperWriter name(String var1);

    public XmlElementWrapperWriter namespace(String var1);

    public XmlElementWrapperWriter required(boolean var1);

    public XmlElementWrapperWriter nillable(boolean var1);
}

