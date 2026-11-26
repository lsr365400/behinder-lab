/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaValue;

public class JavaByte
extends JavaValue {
    byte value;

    public JavaByte(byte by) {
        this.value = by;
    }

    @Override
    public String toString() {
        return "0x" + Integer.toString(this.value & 0xFF, 16);
    }
}

