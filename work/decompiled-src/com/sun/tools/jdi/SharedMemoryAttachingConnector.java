/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;
import com.sun.jdi.connect.Transport;
import com.sun.tools.jdi.GenericAttachingConnector;
import com.sun.tools.jdi.SharedMemoryTransportService;
import java.io.IOException;
import java.util.Map;

public class SharedMemoryAttachingConnector
extends GenericAttachingConnector {
    static final String ARG_NAME = "name";

    public SharedMemoryAttachingConnector() {
        super(new SharedMemoryTransportService());
        this.addStringArgument(ARG_NAME, this.getString("memory_attaching.name.label"), this.getString("memory_attaching.name"), "", true);
        this.transport = new Transport(){

            @Override
            public String name() {
                return "dt_shmem";
            }
        };
    }

    @Override
    public VirtualMachine attach(Map<String, ? extends Connector.Argument> map) throws IOException, IllegalConnectorArgumentsException {
        String string = this.argument(ARG_NAME, map).value();
        return super.attach(string, map);
    }

    @Override
    public String name() {
        return "com.sun.jdi.SharedMemoryAttach";
    }

    @Override
    public String description() {
        return this.getString("memory_attaching.description");
    }
}

