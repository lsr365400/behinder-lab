/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ArrayReference;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.Type;
import jdk.Exported;

@Exported
public interface ArrayType
extends ReferenceType {
    public ArrayReference newInstance(int var1);

    public String componentSignature();

    public String componentTypeName();

    public Type componentType() throws ClassNotLoadedException;
}

