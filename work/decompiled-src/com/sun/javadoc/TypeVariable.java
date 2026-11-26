/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;

public interface TypeVariable
extends Type {
    public Type[] bounds();

    public ProgramElementDoc owner();

    public AnnotationDesc[] annotations();
}

