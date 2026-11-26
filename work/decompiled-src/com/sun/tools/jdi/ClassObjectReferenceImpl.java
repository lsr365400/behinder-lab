/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.ObjectReferenceImpl;

public class ClassObjectReferenceImpl
extends ObjectReferenceImpl
implements ClassObjectReference {
    private ReferenceType reflectedType;

    ClassObjectReferenceImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine, l);
    }

    @Override
    public ReferenceType reflectedType() {
        if (this.reflectedType == null) {
            try {
                JDWP.ClassObjectReference.ReflectedType reflectedType = JDWP.ClassObjectReference.ReflectedType.process(this.vm, this);
                this.reflectedType = this.vm.referenceType(reflectedType.typeID, reflectedType.refTypeTag);
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.reflectedType;
    }

    @Override
    byte typeValueKey() {
        return 99;
    }

    @Override
    public String toString() {
        return "instance of " + this.referenceType().name() + "(reflected class=" + this.reflectedType().name() + ", id=" + this.uniqueID() + ")";
    }
}

