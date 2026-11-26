/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.Bootstrap;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.Transport;
import com.sun.jdi.connect.spi.Connection;
import com.sun.jdi.connect.spi.TransportService;
import com.sun.tools.jdi.ConnectorImpl;
import java.io.IOException;
import java.util.Map;

public class GenericAttachingConnector
extends ConnectorImpl
implements AttachingConnector {
    static final String ARG_ADDRESS = "address";
    static final String ARG_TIMEOUT = "timeout";
    TransportService transportService;
    Transport transport;

    private GenericAttachingConnector(TransportService transportService, boolean bl) {
        this.transportService = transportService;
        this.transport = new Transport(){

            @Override
            public String name() {
                return GenericAttachingConnector.this.transportService.name();
            }
        };
        if (bl) {
            this.addStringArgument(ARG_ADDRESS, this.getString("generic_attaching.address.label"), this.getString("generic_attaching.address"), "", true);
        }
        this.addIntegerArgument(ARG_TIMEOUT, this.getString("generic_attaching.timeout.label"), this.getString("generic_attaching.timeout"), "", false, 0, Integer.MAX_VALUE);
    }

    protected GenericAttachingConnector(TransportService transportService) {
        this(transportService, false);
    }

    public static GenericAttachingConnector create(TransportService transportService) {
        return new GenericAttachingConnector(transportService, true);
    }

    public VirtualMachine attach(String string, Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string2 = this.argument(ARG_TIMEOUT, map).value();
        int n = 0;
        if (string2.length() > 0) {
            n = Integer.decode(string2);
        }
        Connection connection = this.transportService.attach(string, n, 0L);
        return Bootstrap.virtualMachineManager().createVirtualMachine(connection);
    }

    @Override
    public VirtualMachine attach(Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string = this.argument(ARG_ADDRESS, map).value();
        return this.attach(string, map);
    }

    @Override
    public String name() {
        return this.transport.name() + "Attach";
    }

    @Override
    public String description() {
        return this.transportService.description();
    }

    @Override
    public Transport transport() {
        return this.transport;
    }
}

