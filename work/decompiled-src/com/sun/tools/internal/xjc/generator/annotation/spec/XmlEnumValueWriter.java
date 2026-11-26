/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import javax.xml.bind.annotation.XmlEnumValue;

public interface XmlEnumValueWriter
extends JAnnotationWriter<XmlEnumValue> {
    public XmlEnumValueWriter value(String var1);
}

