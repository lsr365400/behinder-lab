/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSWildcard;

public interface XSWildcardFunction<T> {
    public T any(XSWildcard.Any var1);

    public T other(XSWildcard.Other var1);

    public T union(XSWildcard.Union var1);
}

