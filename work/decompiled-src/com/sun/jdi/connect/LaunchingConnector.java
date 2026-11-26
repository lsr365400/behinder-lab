/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.VMStartException;
import java.io.IOException;
import java.util.Map;
import jdk.Exported;

@Exported
public interface LaunchingConnector
extends Connector {
    public VirtualMachine launch(Map<String, ? extends Connector.Argument> var1) throws IOException, IllegalConnectorArgumentsException, VMStartException;
}

