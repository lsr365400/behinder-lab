/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Mirror;
import com.sun.jdi.StackFrame;
import com.sun.jdi.Type;
import jdk.Exported;

@Exported
public interface LocalVariable
extends Mirror,
Comparable<LocalVariable> {
    public String name();

    public String typeName();

    public Type type() throws ClassNotLoadedException;

    public String signature();

    public String genericSignature();

    public boolean isVisible(StackFrame var1);

    public boolean isArgument();

    public boolean equals(Object var1);

    public int hashCode();
}

