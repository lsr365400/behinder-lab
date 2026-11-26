/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.Type;

public interface WildcardType
extends Type {
    public Type[] extendsBounds();

    public Type[] superBounds();
}

