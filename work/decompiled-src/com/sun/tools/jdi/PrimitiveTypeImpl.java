/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.PrimitiveType;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.TypeImpl;

abstract class PrimitiveTypeImpl
extends TypeImpl
implements PrimitiveType {
    PrimitiveTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    abstract PrimitiveValue convert(PrimitiveValue var1) throws InvalidTypeException;

    @Override
    public String toString() {
        return this.name();
    }
}

