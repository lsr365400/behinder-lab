/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.Type;

public interface Parameter {
    public Type type();

    public String name();

    public String typeName();

    public String toString();

    public AnnotationDesc[] annotations();
}

