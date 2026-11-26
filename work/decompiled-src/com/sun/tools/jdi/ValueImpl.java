/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.MirrorImpl;
import com.sun.tools.jdi.ValueContainer;

abstract class ValueImpl
extends MirrorImpl
implements Value {
    ValueImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    static ValueImpl prepareForAssignment(Value value, ValueContainer valueContainer) throws InvalidTypeException, ClassNotLoadedException {
        if (value == null) {
            if (valueContainer.signature().length() == 1) {
                throw new InvalidTypeException("Can't set a primitive type to null");
            }
            return null;
        }
        return ((ValueImpl)value).prepareForAssignmentTo(valueContainer);
    }

    static byte typeValueKey(Value value) {
        if (value == null) {
            return 76;
        }
        return ((ValueImpl)value).typeValueKey();
    }

    abstract ValueImpl prepareForAssignmentTo(ValueContainer var1) throws InvalidTypeException, ClassNotLoadedException;

    abstract byte typeValueKey();
}

