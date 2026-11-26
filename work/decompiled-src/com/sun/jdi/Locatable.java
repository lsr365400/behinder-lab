/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.Location;
import jdk.Exported;

@Exported
public interface Locatable {
    public Location location();
}

