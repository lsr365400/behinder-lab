/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XmlString;

public interface XSXPath
extends XSComponent {
    public XSIdentityConstraint getParent();

    public XmlString getXPath();
}

