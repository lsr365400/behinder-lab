/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.Accessible;
import com.sun.jdi.ClassLoaderReference;
import com.sun.jdi.ClassObjectReference;
import com.sun.jdi.Field;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.Type;
import com.sun.jdi.Value;
import java.util.List;
import java.util.Map;
import jdk.Exported;

@Exported
public interface ReferenceType
extends Type,
Comparable<ReferenceType>,
Accessible {
    @Override
    public String name();

    public String genericSignature();

    public ClassLoaderReference classLoader();

    public String sourceName() throws AbsentInformationException;

    public List<String> sourceNames(String var1) throws AbsentInformationException;

    public List<String> sourcePaths(String var1) throws AbsentInformationException;

    public String sourceDebugExtension() throws AbsentInformationException;

    public boolean isStatic();

    public boolean isAbstract();

    public boolean isFinal();

    public boolean isPrepared();

    public boolean isVerified();

    public boolean isInitialized();

    public boolean failedToInitialize();

    public List<Field> fields();

    public List<Field> visibleFields();

    public List<Field> allFields();

    public Field fieldByName(String var1);

    public List<Method> methods();

    public List<Method> visibleMethods();

    public List<Method> allMethods();

    public List<Method> methodsByName(String var1);

    public List<Method> methodsByName(String var1, String var2);

    public List<ReferenceType> nestedTypes();

    public Value getValue(Field var1);

    public Map<Field, Value> getValues(List<? extends Field> var1);

    public ClassObjectReference classObject();

    public List<Location> allLineLocations() throws AbsentInformationException;

    public List<Location> allLineLocations(String var1, String var2) throws AbsentInformationException;

    public List<Location> locationsOfLine(int var1) throws AbsentInformationException;

    public List<Location> locationsOfLine(String var1, String var2, int var3) throws AbsentInformationException;

    public List<String> availableStrata();

    public String defaultStratum();

    public List<ObjectReference> instances(long var1);

    public boolean equals(Object var1);

    public int hashCode();

    public int majorVersion();

    public int minorVersion();

    public int constantPoolCount();

    public byte[] constantPool();
}

