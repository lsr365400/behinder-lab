/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.FloatType;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveTypeImpl;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class FloatTypeImpl
extends PrimitiveTypeImpl
implements FloatType {
    FloatTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public String signature() {
        return String.valueOf('F');
    }

    @Override
    PrimitiveValue convert(PrimitiveValue primitiveValue) throws InvalidTypeException {
        return this.vm.mirrorOf(((PrimitiveValueImpl)primitiveValue).checkedFloatValue());
    }
}

