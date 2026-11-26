/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ReferenceType;
import com.sun.jdi.TypeComponent;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.MirrorImpl;
import com.sun.tools.jdi.ReferenceTypeImpl;

public abstract class TypeComponentImpl
extends MirrorImpl
implements TypeComponent {
    protected final long ref;
    protected final String name;
    protected final String signature;
    protected final String genericSignature;
    protected final ReferenceTypeImpl declaringType;
    private final int modifiers;

    TypeComponentImpl(VirtualMachine virtualMachine, ReferenceTypeImpl referenceTypeImpl, long l, String string, String string2, String string3, int n) {
        super(virtualMachine);
        this.declaringType = referenceTypeImpl;
        this.ref = l;
        this.name = string;
        this.signature = string2;
        this.genericSignature = string3 != null && string3.length() != 0 ? string3 : null;
        this.modifiers = n;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public String signature() {
        return this.signature;
    }

    @Override
    public String genericSignature() {
        return this.genericSignature;
    }

    @Override
    public int modifiers() {
        return this.modifiers;
    }

    @Override
    public ReferenceType declaringType() {
        return this.declaringType;
    }

    @Override
    public boolean isStatic() {
        return this.isModifierSet(8);
    }

    @Override
    public boolean isFinal() {
        return this.isModifierSet(16);
    }

    @Override
    public boolean isPrivate() {
        return this.isModifierSet(2);
    }

    @Override
    public boolean isPackagePrivate() {
        return !this.isModifierSet(7);
    }

    @Override
    public boolean isProtected() {
        return this.isModifierSet(4);
    }

    @Override
    public boolean isPublic() {
        return this.isModifierSet(1);
    }

    @Override
    public boolean isSynthetic() {
        return this.isModifierSet(-268435456);
    }

    long ref() {
        return this.ref;
    }

    boolean isModifierSet(int n) {
        return (this.modifiers & n) != 0;
    }
}

