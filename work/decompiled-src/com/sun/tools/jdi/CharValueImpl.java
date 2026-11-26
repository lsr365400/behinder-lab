/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.CharValue;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class CharValueImpl
extends PrimitiveValueImpl
implements CharValue {
    private char value;

    CharValueImpl(VirtualMachine virtualMachine, char c) {
        super(virtualMachine);
        this.value = c;
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof CharValue) {
            return this.value == ((CharValue)object).value() && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.intValue();
    }

    @Override
    public int compareTo(CharValue charValue) {
        char c = charValue.value();
        return this.value() - c;
    }

    @Override
    public Type type() {
        return this.vm.theCharType();
    }

    @Override
    public char value() {
        return this.value;
    }

    @Override
    public boolean booleanValue() {
        return this.value != '\u0000';
    }

    @Override
    public byte byteValue() {
        return (byte)this.value;
    }

    @Override
    public char charValue() {
        return this.value;
    }

    @Override
    public short shortValue() {
        return (short)this.value;
    }

    @Override
    public int intValue() {
        return this.value;
    }

    @Override
    public long longValue() {
        return this.value;
    }

    @Override
    public float floatValue() {
        return this.value;
    }

    @Override
    public double doubleValue() {
        return this.value;
    }

    @Override
    public String toString() {
        return "" + this.value;
    }

    @Override
    byte checkedByteValue() throws InvalidTypeException {
        if (this.value > '\u007f') {
            throw new InvalidTypeException("Can't convert " + this.value + " to byte");
        }
        return super.checkedByteValue();
    }

    @Override
    short checkedShortValue() throws InvalidTypeException {
        if (this.value > Short.MAX_VALUE) {
            throw new InvalidTypeException("Can't convert " + this.value + " to short");
        }
        return super.checkedShortValue();
    }

    @Override
    byte typeValueKey() {
        return 67;
    }
}

