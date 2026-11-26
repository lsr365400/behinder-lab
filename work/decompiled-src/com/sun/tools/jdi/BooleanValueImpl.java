/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.BooleanValue;
import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class BooleanValueImpl
extends PrimitiveValueImpl
implements BooleanValue {
    private boolean value;

    BooleanValueImpl(VirtualMachine virtualMachine, boolean bl) {
        super(virtualMachine);
        this.value = bl;
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof BooleanValue) {
            return this.value == ((BooleanValue)object).value() && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.intValue();
    }

    @Override
    public Type type() {
        return this.vm.theBooleanType();
    }

    @Override
    public boolean value() {
        return this.value;
    }

    @Override
    public boolean booleanValue() {
        return this.value;
    }

    @Override
    public byte byteValue() {
        return (byte)(this.value ? 1 : 0);
    }

    @Override
    public char charValue() {
        return (char)(this.value ? 1 : 0);
    }

    @Override
    public short shortValue() {
        return (short)(this.value ? 1 : 0);
    }

    @Override
    public int intValue() {
        return this.value ? 1 : 0;
    }

    @Override
    public long longValue() {
        return this.value ? 1 : 0;
    }

    @Override
    public float floatValue() {
        return (float)(this.value ? 1.0 : 0.0);
    }

    @Override
    public double doubleValue() {
        return this.value ? 1.0 : 0.0;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    byte typeValueKey() {
        return 90;
    }
}

