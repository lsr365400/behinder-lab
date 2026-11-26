/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSTerm;

public interface XSModelGroupDecl
extends XSDeclaration,
XSTerm {
    public XSModelGroup getModelGroup();
}

