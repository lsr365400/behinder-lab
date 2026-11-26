/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Locatable;
import com.sun.jdi.Location;
import com.sun.jdi.Mirror;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;
import java.util.List;
import java.util.Map;
import jdk.Exported;

@Exported
public interface StackFrame
extends Mirror,
Locatable {
    @Override
    public Location location();

    public ThreadReference thread();

    public ObjectReference thisObject();

    public List<LocalVariable> visibleVariables() throws AbsentInformationException;

    public LocalVariable visibleVariableByName(String var1) throws AbsentInformationException;

    public Value getValue(LocalVariable var1);

    public Map<LocalVariable, Value> getValues(List<? extends LocalVariable> var1);

    public void setValue(LocalVariable var1, Value var2) throws InvalidTypeException, ClassNotLoadedException;

    public List<Value> getArgumentValues();
}

