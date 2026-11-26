/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.DoubleType;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveTypeImpl;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class DoubleTypeImpl
extends PrimitiveTypeImpl
implements DoubleType {
    DoubleTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public String signature() {
        return String.valueOf('D');
    }

    @Override
    PrimitiveValue convert(PrimitiveValue primitiveValue) throws InvalidTypeException {
        return this.vm.mirrorOf(((PrimitiveValueImpl)primitiveValue).checkedDoubleValue());
    }
}

