/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.ReferenceType;
import com.sun.jdi.request.ClassPrepareRequest;

interface ReferenceTypeSpec {
    public boolean matches(ReferenceType var1);

    public ClassPrepareRequest createPrepareRequest();

    public int hashCode();

    public boolean equals(Object var1);
}

