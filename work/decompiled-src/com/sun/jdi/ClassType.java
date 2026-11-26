/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.InvocationException;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;
import java.util.List;
import jdk.Exported;

@Exported
public interface ClassType
extends ReferenceType {
    public static final int INVOKE_SINGLE_THREADED = 1;

    public ClassType superclass();

    public List<InterfaceType> interfaces();

    public List<InterfaceType> allInterfaces();

    public List<ClassType> subclasses();

    public boolean isEnum();

    public void setValue(Field var1, Value var2) throws InvalidTypeException, ClassNotLoadedException;

    public Value invokeMethod(ThreadReference var1, Method var2, List<? extends Value> var3, int var4) throws InvalidTypeException, ClassNotLoadedException, IncompatibleThreadStateException, InvocationException;

    public ObjectReference newInstance(ThreadReference var1, Method var2, List<? extends Value> var3, int var4) throws InvalidTypeException, ClassNotLoadedException, IncompatibleThreadStateException, InvocationException;

    public Method concreteMethodByName(String var1, String var2);
}

