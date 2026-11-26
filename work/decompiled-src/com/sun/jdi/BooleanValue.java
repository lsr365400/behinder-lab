/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.PrimitiveValue;
import jdk.Exported;

@Exported
public interface BooleanValue
extends PrimitiveValue {
    public boolean value();

    public boolean equals(Object var1);

    public int hashCode();
}

