/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Type;

interface ValueContainer {
    public Type type() throws ClassNotLoadedException;

    public Type findType(String var1) throws ClassNotLoadedException;

    public String typeName();

    public String signature();
}

