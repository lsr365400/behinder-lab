/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.VirtualMachineManager;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.LaunchingConnector;

public interface VirtualMachineManagerService
extends VirtualMachineManager {
    public void setDefaultConnector(LaunchingConnector var1);

    public void addConnector(Connector var1);

    public void removeConnector(Connector var1);
}

