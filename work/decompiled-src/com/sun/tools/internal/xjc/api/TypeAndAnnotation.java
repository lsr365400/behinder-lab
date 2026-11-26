/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.codemodel.internal.JAnnotatable;
import com.sun.codemodel.internal.JType;

public interface TypeAndAnnotation {
    public JType getTypeClass();

    public void annotate(JAnnotatable var1);

    public boolean equals(Object var1);
}

