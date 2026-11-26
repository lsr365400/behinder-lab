/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.LaunchingConnector;
import com.sun.jdi.connect.ListeningConnector;
import com.sun.jdi.connect.spi.Connection;
import java.io.IOException;
import java.util.List;
import jdk.Exported;

@Exported
public interface VirtualMachineManager {
    public LaunchingConnector defaultConnector();

    public List<LaunchingConnector> launchingConnectors();

    public List<AttachingConnector> attachingConnectors();

    public List<ListeningConnector> listeningConnectors();

    public List<Connector> allConnectors();

    public List<VirtualMachine> connectedVirtualMachines();

    public int majorInterfaceVersion();

    public int minorInterfaceVersion();

    public VirtualMachine createVirtualMachine(Connection var1, Process var2) throws IOException;

    public VirtualMachine createVirtualMachine(Connection var1) throws IOException;
}

