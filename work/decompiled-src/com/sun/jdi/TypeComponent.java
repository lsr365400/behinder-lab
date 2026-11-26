/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.Accessible;
import com.sun.jdi.Mirror;
import com.sun.jdi.ReferenceType;
import jdk.Exported;

@Exported
public interface TypeComponent
extends Mirror,
Accessible {
    public String name();

    public String signature();

    public String genericSignature();

    public ReferenceType declaringType();

    public boolean isStatic();

    public boolean isFinal();

    public boolean isSynthetic();
}

