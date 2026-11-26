/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import java.io.IOException;
import java.util.Map;
import jdk.Exported;

@Exported
public interface ListeningConnector
extends Connector {
    public boolean supportsMultipleConnections();

    public String startListening(Map<String, ? extends Connector.Argument> var1) throws IOException, IllegalConnectorArgumentsException;

    public void stopListening(Map<String, ? extends Connector.Argument> var1) throws IOException, IllegalConnectorArgumentsException;

    public VirtualMachine accept(Map<String, ? extends Connector.Argument> var1) throws IOException, IllegalConnectorArgumentsException;
}

