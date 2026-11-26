/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XmlString;

public interface XSAttributeUse
extends XSComponent {
    public boolean isRequired();

    public XSAttributeDecl getDecl();

    public XmlString getDefaultValue();

    public XmlString getFixedValue();
}

