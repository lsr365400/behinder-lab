/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlSeeAlso;

public interface XmlSeeAlsoWriter
extends JAnnotationWriter<XmlSeeAlso> {
    public XmlSeeAlsoWriter value(Class var1);

    public XmlSeeAlsoWriter value(JType var1);
}

