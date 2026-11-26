/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.Type;

public interface ThrowsTag
extends Tag {
    public String exceptionName();

    public String exceptionComment();

    public ClassDoc exception();

    public Type exceptionType();
}

