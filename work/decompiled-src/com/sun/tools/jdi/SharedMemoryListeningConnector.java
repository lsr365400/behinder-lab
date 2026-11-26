/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.Transport;
import com.sun.tools.jdi.GenericListeningConnector;
import com.sun.tools.jdi.SharedMemoryTransportService;
import java.io.IOException;
import java.util.Map;

public class SharedMemoryListeningConnector
extends GenericListeningConnector {
    static final String ARG_NAME = "name";

    public SharedMemoryListeningConnector() {
        super(new SharedMemoryTransportService());
        this.addStringArgument(ARG_NAME, this.getString("memory_listening.name.label"), this.getString("memory_listening.name"), "", false);
        this.transport = new Transport(){

            @Override
            public String name() {
                return "dt_shmem";
            }
        };
    }

    @Override
    public String startListening(Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string = this.argument(ARG_NAME, map).value();
        if (string.length() == 0) {
            assert (this.transportService instanceof SharedMemoryTransportService);
            SharedMemoryTransportService sharedMemoryTransportService = (SharedMemoryTransportService)this.transportService;
            string = sharedMemoryTransportService.defaultAddress();
        }
        return super.startListening(string, map);
    }

    @Override
    public String name() {
        return "com.sun.jdi.SharedMemoryListen";
    }

    @Override
    public String description() {
        return this.getString("memory_listening.description");
    }
}

