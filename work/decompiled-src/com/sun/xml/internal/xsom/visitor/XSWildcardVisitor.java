/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSWildcard;

public interface XSWildcardVisitor {
    public void any(XSWildcard.Any var1);

    public void other(XSWildcard.Other var1);

    public void union(XSWildcard.Union var1);
}

