/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.Mirror;
import jdk.Exported;

@Exported
public interface Type
extends Mirror {
    public String signature();

    public String name();
}

