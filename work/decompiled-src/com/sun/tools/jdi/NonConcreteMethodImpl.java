/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.InternalException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Location;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.LocationImpl;
import com.sun.tools.jdi.MethodImpl;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.SDE;
import java.util.ArrayList;
import java.util.List;

public class NonConcreteMethodImpl
extends MethodImpl {
    private Location location = null;

    NonConcreteMethodImpl(VirtualMachine virtualMachine, ReferenceTypeImpl referenceTypeImpl, long l, String string, String string2, String string3, int n) {
        super(virtualMachine, referenceTypeImpl, l, string, string2, string3, n);
    }

    @Override
    public Location location() {
        if (this.isAbstract()) {
            return null;
        }
        if (this.location == null) {
            this.location = new LocationImpl(this.vm, this, -1L);
        }
        return this.location;
    }

    @Override
    public List<Location> allLineLocations(String string, String string2) {
        return new ArrayList<Location>(0);
    }

    @Override
    public List<Location> allLineLocations(SDE.Stratum stratum, String string) {
        return new ArrayList<Location>(0);
    }

    @Override
    public List<Location> locationsOfLine(String string, String string2, int n) {
        return new ArrayList<Location>(0);
    }

    @Override
    public List<Location> locationsOfLine(SDE.Stratum stratum, String string, int n) {
        return new ArrayList<Location>(0);
    }

    @Override
    public Location locationOfCodeIndex(long l) {
        return null;
    }

    @Override
    public List<LocalVariable> variables() throws AbsentInformationException {
        throw new AbsentInformationException();
    }

    @Override
    public List<LocalVariable> variablesByName(String string) throws AbsentInformationException {
        throw new AbsentInformationException();
    }

    @Override
    public List<LocalVariable> arguments() throws AbsentInformationException {
        throw new AbsentInformationException();
    }

    @Override
    public byte[] bytecodes() {
        return new byte[0];
    }

    @Override
    int argSlotCount() throws AbsentInformationException {
        throw new InternalException("should not get here");
    }
}

