/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.SerialFieldTag;
import com.sun.javadoc.Type;

public interface FieldDoc
extends MemberDoc {
    public Type type();

    public boolean isTransient();

    public boolean isVolatile();

    public SerialFieldTag[] serialFieldTags();

    public Object constantValue();

    public String constantValueExpression();
}

