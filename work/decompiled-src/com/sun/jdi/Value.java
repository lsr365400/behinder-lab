/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.Mirror;
import com.sun.jdi.Type;
import jdk.Exported;

@Exported
public interface Value
extends Mirror {
    public Type type();
}

