/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlElementRef;

public interface XmlElementRefWriter
extends JAnnotationWriter<XmlElementRef> {
    public XmlElementRefWriter name(String var1);

    public XmlElementRefWriter type(Class var1);

    public XmlElementRefWriter type(JType var1);

    public XmlElementRefWriter namespace(String var1);

    public XmlElementRefWriter required(boolean var1);
}

