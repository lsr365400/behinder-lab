/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlSchemaType;

public interface XmlSchemaTypeWriter
extends JAnnotationWriter<XmlSchemaType> {
    public XmlSchemaTypeWriter name(String var1);

    public XmlSchemaTypeWriter type(Class var1);

    public XmlSchemaTypeWriter type(JType var1);

    public XmlSchemaTypeWriter namespace(String var1);
}

