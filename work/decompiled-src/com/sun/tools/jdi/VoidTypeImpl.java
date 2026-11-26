/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.VoidType;
import com.sun.tools.jdi.TypeImpl;

public class VoidTypeImpl
extends TypeImpl
implements VoidType {
    VoidTypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public String signature() {
        return String.valueOf('V');
    }

    @Override
    public String toString() {
        return this.name();
    }
}

