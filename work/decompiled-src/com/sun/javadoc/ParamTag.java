/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.Tag;

public interface ParamTag
extends Tag {
    public String parameterName();

    public String parameterComment();

    public boolean isTypeParameter();
}

