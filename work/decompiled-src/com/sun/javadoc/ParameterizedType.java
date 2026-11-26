/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Type;

public interface ParameterizedType
extends Type {
    @Override
    public ClassDoc asClassDoc();

    public Type[] typeArguments();

    public Type superclassType();

    public Type[] interfaceTypes();

    public Type containingType();
}

