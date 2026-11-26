/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlEnum;

public interface XmlEnumWriter
extends JAnnotationWriter<XmlEnum> {
    public XmlEnumWriter value(Class var1);

    public XmlEnumWriter value(JType var1);
}

