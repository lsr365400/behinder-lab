/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSXPath;
import java.util.List;

public interface XSIdentityConstraint
extends XSComponent {
    public static final short KEY = 0;
    public static final short KEYREF = 1;
    public static final short UNIQUE = 2;

    public XSElementDecl getParent();

    public String getName();

    public String getTargetNamespace();

    public short getCategory();

    public XSXPath getSelector();

    public List<XSXPath> getFields();

    public XSIdentityConstraint getReferencedKey();
}

