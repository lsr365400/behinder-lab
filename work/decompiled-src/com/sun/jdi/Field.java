/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Type;
import com.sun.jdi.TypeComponent;
import jdk.Exported;

@Exported
public interface Field
extends TypeComponent,
Comparable<Field> {
    public String typeName();

    public Type type() throws ClassNotLoadedException;

    public boolean isTransient();

    public boolean isVolatile();

    public boolean isEnumConstant();

    public boolean equals(Object var1);

    public int hashCode();
}

