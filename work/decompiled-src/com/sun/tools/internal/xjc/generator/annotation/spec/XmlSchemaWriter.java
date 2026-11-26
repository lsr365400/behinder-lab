/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.tools.internal.xjc.generator.annotation.spec.XmlNsWriter;
import javax.xml.bind.annotation.XmlNsForm;
import javax.xml.bind.annotation.XmlSchema;

public interface XmlSchemaWriter
extends JAnnotationWriter<XmlSchema> {
    public XmlSchemaWriter location(String var1);

    public XmlSchemaWriter namespace(String var1);

    public XmlNsWriter xmlns();

    public XmlSchemaWriter elementFormDefault(XmlNsForm var1);

    public XmlSchemaWriter attributeFormDefault(XmlNsForm var1);
}

