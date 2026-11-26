/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.Value;
import java.util.List;
import jdk.Exported;

@Exported
public interface ArrayReference
extends ObjectReference {
    public int length();

    public Value getValue(int var1);

    public List<Value> getValues();

    public List<Value> getValues(int var1, int var2);

    public void setValue(int var1, Value var2) throws InvalidTypeException, ClassNotLoadedException;

    public void setValues(List<? extends Value> var1) throws InvalidTypeException, ClassNotLoadedException;

    public void setValues(int var1, List<? extends Value> var2, int var3, int var4) throws InvalidTypeException, ClassNotLoadedException;
}

