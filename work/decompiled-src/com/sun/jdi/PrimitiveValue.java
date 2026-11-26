/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.Value;
import jdk.Exported;

@Exported
public interface PrimitiveValue
extends Value {
    public boolean booleanValue();

    public byte byteValue();

    public char charValue();

    public short shortValue();

    public int intValue();

    public long longValue();

    public float floatValue();

    public double doubleValue();
}

