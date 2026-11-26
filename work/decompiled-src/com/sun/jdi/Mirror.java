/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.VirtualMachine;
import jdk.Exported;

@Exported
public interface Mirror {
    public VirtualMachine virtualMachine();

    public String toString();
}

