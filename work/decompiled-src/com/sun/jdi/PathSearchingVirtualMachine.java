/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.VirtualMachine;
import java.util.List;
import jdk.Exported;

@Exported
public interface PathSearchingVirtualMachine
extends VirtualMachine {
    public List<String> classPath();

    public List<String> bootClassPath();

    public String baseDirectory();
}

