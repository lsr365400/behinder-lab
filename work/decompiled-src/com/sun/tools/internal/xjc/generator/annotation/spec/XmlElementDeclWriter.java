/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.annotation.spec;

import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JType;
import javax.xml.bind.annotation.XmlElementDecl;

public interface XmlElementDeclWriter
extends JAnnotationWriter<XmlElementDecl> {
    public XmlElementDeclWriter name(String var1);

    public XmlElementDeclWriter scope(Class var1);

    public XmlElementDeclWriter scope(JType var1);

    public XmlElementDeclWriter namespace(String var1);

    public XmlElementDeclWriter defaultValue(String var1);

    public XmlElementDeclWriter substitutionHeadNamespace(String var1);

    public XmlElementDeclWriter substitutionHeadName(String var1);
}

