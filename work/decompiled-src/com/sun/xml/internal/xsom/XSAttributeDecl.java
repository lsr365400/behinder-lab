/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XmlString;

public interface XSAttributeDecl
extends XSDeclaration {
    public XSSimpleType getType();

    public XmlString getDefaultValue();

    public XmlString getFixedValue();
}

