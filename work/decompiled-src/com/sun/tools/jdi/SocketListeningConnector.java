/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.Transport;
import com.sun.tools.jdi.GenericListeningConnector;
import com.sun.tools.jdi.SocketTransportService;
import java.io.IOException;
import java.util.Map;

public class SocketListeningConnector
extends GenericListeningConnector {
    static final String ARG_PORT = "port";
    static final String ARG_LOCALADDR = "localAddress";

    public SocketListeningConnector() {
        super(new SocketTransportService());
        this.addIntegerArgument(ARG_PORT, this.getString("socket_listening.port.label"), this.getString("socket_listening.port"), "", false, 0, Integer.MAX_VALUE);
        this.addStringArgument(ARG_LOCALADDR, this.getString("socket_listening.localaddr.label"), this.getString("socket_listening.localaddr"), "", false);
        this.transport = new Transport(){

            @Override
            public String name() {
                return "dt_socket";
            }
        };
    }

    @Override
    public String startListening(Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string = this.argument(ARG_PORT, map).value();
        String string2 = this.argument(ARG_LOCALADDR, map).value();
        if (string.length() == 0) {
            string = "0";
        }
        string2 = string2.length() > 0 ? string2 + ":" + string : string;
        return super.startListening(string2, map);
    }

    @Override
    public String name() {
        return "com.sun.jdi.SocketListen";
    }

    @Override
    public String description() {
        return this.getString("socket_listening.description");
    }
}

