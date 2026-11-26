/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Locatable;
import com.sun.jdi.Location;
import com.sun.jdi.Type;
import com.sun.jdi.TypeComponent;
import java.util.List;
import jdk.Exported;

@Exported
public interface Method
extends TypeComponent,
Locatable,
Comparable<Method> {
    public String returnTypeName();

    public Type returnType() throws ClassNotLoadedException;

    public List<String> argumentTypeNames();

    public List<Type> argumentTypes() throws ClassNotLoadedException;

    public boolean isAbstract();

    default public boolean isDefault() {
        throw new UnsupportedOperationException();
    }

    public boolean isSynchronized();

    public boolean isNative();

    public boolean isVarArgs();

    public boolean isBridge();

    public boolean isConstructor();

    public boolean isStaticInitializer();

    public boolean isObsolete();

    public List<Location> allLineLocations() throws AbsentInformationException;

    public List<Location> allLineLocations(String var1, String var2) throws AbsentInformationException;

    public List<Location> locationsOfLine(int var1) throws AbsentInformationException;

    public List<Location> locationsOfLine(String var1, String var2, int var3) throws AbsentInformationException;

    public Location locationOfCodeIndex(long var1);

    public List<LocalVariable> variables() throws AbsentInformationException;

    public List<LocalVariable> variablesByName(String var1) throws AbsentInformationException;

    public List<LocalVariable> arguments() throws AbsentInformationException;

    public byte[] bytecodes();

    @Override
    public Location location();

    public boolean equals(Object var1);

    public int hashCode();
}

