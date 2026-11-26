/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.StringReference;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.ObjectReferenceImpl;
import com.sun.tools.jdi.VirtualMachineImpl;

public class StringReferenceImpl
extends ObjectReferenceImpl
implements StringReference {
    private String value;

    StringReferenceImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine, l);
    }

    @Override
    public String value() {
        if (this.value == null) {
            try {
                this.value = JDWP.StringReference.Value.process((VirtualMachineImpl)this.vm, (ObjectReferenceImpl)this).stringValue;
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.value;
    }

    @Override
    public String toString() {
        return "\"" + this.value() + "\"";
    }

    @Override
    byte typeValueKey() {
        return 115;
    }
}

