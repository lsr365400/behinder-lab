/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.InvocationException;
import com.sun.jdi.Method;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;
import java.util.List;
import java.util.Map;
import jdk.Exported;

@Exported
public interface ObjectReference
extends Value {
    public static final int INVOKE_SINGLE_THREADED = 1;
    public static final int INVOKE_NONVIRTUAL = 2;

    public ReferenceType referenceType();

    public Value getValue(Field var1);

    public Map<Field, Value> getValues(List<? extends Field> var1);

    public void setValue(Field var1, Value var2) throws InvalidTypeException, ClassNotLoadedException;

    public Value invokeMethod(ThreadReference var1, Method var2, List<? extends Value> var3, int var4) throws InvalidTypeException, ClassNotLoadedException, IncompatibleThreadStateException, InvocationException;

    public void disableCollection();

    public void enableCollection();

    public boolean isCollected();

    public long uniqueID();

    public List<ThreadReference> waitingThreads() throws IncompatibleThreadStateException;

    public ThreadReference owningThread() throws IncompatibleThreadStateException;

    public int entryCount() throws IncompatibleThreadStateException;

    public List<ObjectReference> referringObjects(long var1);

    public boolean equals(Object var1);

    public int hashCode();
}

