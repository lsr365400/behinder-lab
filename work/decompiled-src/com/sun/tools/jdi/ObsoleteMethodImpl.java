/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Location;
import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.NonConcreteMethodImpl;
import com.sun.tools.jdi.ReferenceTypeImpl;
import java.util.ArrayList;
import java.util.List;

public class ObsoleteMethodImpl
extends NonConcreteMethodImpl {
    private Location location = null;

    ObsoleteMethodImpl(VirtualMachine virtualMachine, ReferenceTypeImpl referenceTypeImpl) {
        super(virtualMachine, referenceTypeImpl, 0L, "<obsolete>", "", null, 0);
    }

    @Override
    public boolean isObsolete() {
        return true;
    }

    @Override
    public String returnTypeName() {
        return "<unknown>";
    }

    @Override
    public Type returnType() throws ClassNotLoadedException {
        throw new ClassNotLoadedException("type unknown");
    }

    @Override
    public List<String> argumentTypeNames() {
        return new ArrayList<String>();
    }

    @Override
    public List<String> argumentSignatures() {
        return new ArrayList<String>();
    }

    @Override
    Type argumentType(int n) throws ClassNotLoadedException {
        throw new ClassNotLoadedException("type unknown");
    }

    @Override
    public List<Type> argumentTypes() throws ClassNotLoadedException {
        return new ArrayList<Type>();
    }
}

