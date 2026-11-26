/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.Type;

public interface AnnotatedType
extends Type {
    public AnnotationDesc[] annotations();

    public Type underlyingType();
}

