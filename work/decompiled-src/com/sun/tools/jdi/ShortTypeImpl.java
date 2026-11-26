/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.ShortType;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.PrimitiveTypeImpl;
import com.sun.tools.jdi.PrimitiveValueImpl;

public class ShortTypeImpl
extends PrimitiveTypeImpl
implements ShortType {
    ShortTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public String signature() {
        return String.valueOf('S');
    }

    @Override
    PrimitiveValue convert(PrimitiveValue primitiveValue) throws InvalidTypeException {
        return this.vm.mirrorOf(((PrimitiveValueImpl)primitiveValue).checkedShortValue());
    }
}

