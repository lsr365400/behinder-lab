/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.JNITypeParser;
import com.sun.tools.jdi.MirrorImpl;

public abstract class TypeImpl
extends MirrorImpl
implements Type {
    private String myName = null;

    TypeImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
    }

    @Override
    public abstract String signature();

    @Override
    public String name() {
        if (this.myName == null) {
            JNITypeParser jNITypeParser = new JNITypeParser(this.signature());
            this.myName = jNITypeParser.typeName();
        }
        return this.myName;
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof Type) {
            Type type = (Type)object;
            return this.signature().equals(type.signature()) && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.signature().hashCode();
    }
}

