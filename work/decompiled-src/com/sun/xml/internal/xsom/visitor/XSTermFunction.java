/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSWildcard;

public interface XSTermFunction<T> {
    public T wildcard(XSWildcard var1);

    public T modelGroupDecl(XSModelGroupDecl var1);

    public T modelGroup(XSModelGroup var1);

    public T elementDecl(XSElementDecl var1);
}

