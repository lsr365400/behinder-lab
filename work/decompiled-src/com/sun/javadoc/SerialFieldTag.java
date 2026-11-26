/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Tag;

public interface SerialFieldTag
extends Tag,
Comparable<Object> {
    public String fieldName();

    public String fieldType();

    public ClassDoc fieldTypeDoc();

    public String description();

    @Override
    public int compareTo(Object var1);
}

