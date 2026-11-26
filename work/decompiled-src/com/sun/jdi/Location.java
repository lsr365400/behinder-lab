/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.Method;
import com.sun.jdi.Mirror;
import com.sun.jdi.ReferenceType;
import jdk.Exported;

@Exported
public interface Location
extends Mirror,
Comparable<Location> {
    public ReferenceType declaringType();

    public Method method();

    public long codeIndex();

    public String sourceName() throws AbsentInformationException;

    public String sourceName(String var1) throws AbsentInformationException;

    public String sourcePath() throws AbsentInformationException;

    public String sourcePath(String var1) throws AbsentInformationException;

    public int lineNumber();

    public int lineNumber(String var1);

    public boolean equals(Object var1);

    public int hashCode();
}

