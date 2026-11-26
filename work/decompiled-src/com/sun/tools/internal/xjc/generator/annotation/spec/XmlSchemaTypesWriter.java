/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.tools.internal.xjc.generator.annotation.spec.XmlSchemaTypeWriter;
import javax.xml.bind.annotation.XmlSchemaTypes;

public interface XmlSchemaTypesWriter
extends JAnnotationWriter<XmlSchemaTypes> {
    public XmlSchemaTypeWriter value();
}

