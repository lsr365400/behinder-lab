/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSWildcard;

public interface XSTermFunctionWithParam<T, P> {
    public T wildcard(XSWildcard var1, P var2);

    public T modelGroupDecl(XSModelGroupDecl var1, P var2);

    public T modelGroup(XSModelGroup var1, P var2);

    public T elementDecl(XSElementDecl var1, P var2);
}

