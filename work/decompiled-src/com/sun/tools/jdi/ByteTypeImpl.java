/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ByteType;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveTypeImpl;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class ByteTypeImpl
extends PrimitiveTypeImpl
implements ByteType {
    ByteTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public String signature() {
        return String.valueOf('B');
    }

    @Override
    PrimitiveValue convert(PrimitiveValue primitiveValue) throws InvalidTypeException {
        return this.vm.mirrorOf(((PrimitiveValueImpl)primitiveValue).checkedByteValue());
    }
}

