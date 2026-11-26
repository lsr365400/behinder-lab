/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.VoidValue;
import com.sun.tools.jdi.ValueContainer;
import com.sun.tools.jdi.ValueImpl;

public class VoidValueImpl
extends ValueImpl
implements VoidValue {
    VoidValueImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public boolean equals(Object object) {
        return object != null && object instanceof VoidValue && super.equals(object);
    }

    @Override
    public int hashCode() {
        return 47245;
    }

    @Override
    public Type type() {
        return this.vm.theVoidType();
    }

    @Override
    ValueImpl prepareForAssignmentTo(ValueContainer valueContainer) throws InvalidTypeException {
        if ("void".equals(valueContainer.typeName())) {
            return this;
        }
        throw new InvalidTypeException();
    }

    @Override
    public String toString() {
        return "<void value>";
    }

    @Override
    byte typeValueKey() {
        return 86;
    }
}

