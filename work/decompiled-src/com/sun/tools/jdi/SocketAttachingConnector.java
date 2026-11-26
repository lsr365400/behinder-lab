/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.Transport;
import com.sun.tools.jdi.GenericAttachingConnector;
import com.sun.tools.jdi.SocketTransportService;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

public class SocketAttachingConnector
extends GenericAttachingConnector {
    static final String ARG_PORT = "port";
    static final String ARG_HOST = "hostname";

    public SocketAttachingConnector() {
        super(new SocketTransportService());
        String string;
        try {
            string = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException unknownHostException) {
            string = "";
        }
        this.addStringArgument(ARG_HOST, this.getString("socket_attaching.host.label"), this.getString("socket_attaching.host"), string, false);
        this.addIntegerArgument(ARG_PORT, this.getString("socket_attaching.port.label"), this.getString("socket_attaching.port"), "", true, 0, Integer.MAX_VALUE);
        this.transport = new Transport(){

            @Override
            public String name() {
                return "dt_socket";
            }
        };
    }

    @Override
    public VirtualMachine attach(Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string = this.argument(ARG_HOST, map).value();
        if (string.length() > 0) {
            string = string + ":";
        }
        String string2 = string + this.argument(ARG_PORT, map).value();
        return super.attach(string2, map);
    }

    @Override
    public String name() {
        return "com.sun.jdi.SocketAttach";
    }

    @Override
    public String description() {
        return this.getString("socket_attaching.description");
    }
}

