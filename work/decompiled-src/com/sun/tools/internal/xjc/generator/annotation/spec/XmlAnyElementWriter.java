/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlAnyElement;

public interface XmlAnyElementWriter
extends JAnnotationWriter<XmlAnyElement> {
    public XmlAnyElementWriter value(Class var1);

    public XmlAnyElementWriter value(JType var1);

    public XmlAnyElementWriter lax(boolean var1);
}

